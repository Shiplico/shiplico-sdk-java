package com.shiplico;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.shiplico.exception.ApiConnectionException;
import com.shiplico.exception.ApiException;
import com.shiplico.exception.ShiplicoException;
import com.shiplico.exception.Violation;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/** Sends the calls, and tries again when a second call is safe. The services use it: call them instead. */
public final class ApiClient {
    static final ObjectMapper JSON = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .serializationInclusion(JsonInclude.Include.NON_NULL)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    /** A web page cannot wait longer than this for the API, in seconds. */
    private static final int MAX_DELAY = 10;

    private final ShiplicoClient.Builder options;
    private final String baseUrl;
    private final HttpClient http;

    ApiClient(ShiplicoClient.Builder options, String baseUrl, HttpClient http) {
        this.options = options;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.http = http;
    }

    /** Sends a call and reads its answer. */
    public <T> T request(String method, String path, @Nullable Object body, Class<T> type) {
        return read(send(method, path, body), type);
    }

    /** Sends a call that has no answer to read. */
    public void request(String method, String path) {
        send(method, path, null);
    }

    /** Reads a list. A null value leaves its filter out. */
    public <T> Page<T> page(String path, Map<String, ? extends @Nullable Object> query, Class<T> type) {
        String search = query.entrySet().stream()
                .filter(parameter -> parameter.getValue() != null)
                .map(parameter -> encode(parameter.getKey()) + "=" + encode(String.valueOf(parameter.getValue())))
                .collect(Collectors.joining("&"));
        JsonNode answer = request("GET", search.isEmpty() ? path : path + "?" + search, null, JsonNode.class);

        List<T> items = new ArrayList<>();
        for (JsonNode item : answer.path("member")) {
            items.add(convert(item, type));
        }
        JsonNode next = answer.path("view").path("next");

        return new Page<>(
                items,
                answer.path("totalItems").asInt(),
                next.isTextual() ? () -> page(next.asText(), Map.of(), type) : null);
    }

    /** Writes an identifier in an address. */
    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String send(String method, String path, @Nullable Object body) {
        HttpRequest request = build(method, path, body);

        for (int attempt = 0; ; attempt++) {
            Integer status = null;
            ShiplicoException error;
            try {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 300) {
                    return response.body();
                }
                status = response.statusCode();
                error = error(response);
            } catch (IOException exception) {
                error = new ApiConnectionException("The API cannot be reached: " + exception, exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new ApiConnectionException("The call was interrupted.", exception);
            }

            Duration delay = attempt < options.maxRetries ? delay(method, status, error, attempt) : null;
            if (delay == null) {
                throw error;
            }
            options.sleep.accept(delay);
        }
    }

    private HttpRequest build(String method, String path, @Nullable Object body) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(options.timeout)
                .header("Accept", "application/ld+json")
                .header("Authorization", "Bearer " + options.apiKey)
                .header("User-Agent", "shiplico-sdk-java/" + ShiplicoClient.VERSION);
        if (options.locale != null) {
            request.header("Accept-Language", options.locale);
        }
        if (body == null) {
            return request.method(method, HttpRequest.BodyPublishers.noBody()).build();
        }

        try {
            return request.header("Content-Type", "application/ld+json")
                    .method(method, HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)))
                    .build();
        } catch (JsonProcessingException exception) {
            throw new ShiplicoException("The body cannot be written.", exception);
        }
    }

    /** The answer to a wrong key is a text, and a proxy answers with HTML. */
    private static ApiException error(HttpResponse<String> response) {
        JsonNode error;
        try {
            error = JSON.readTree(response.body());
        } catch (JsonProcessingException exception) {
            error = JSON.createObjectNode();
        }

        List<Violation> violations = new ArrayList<>();
        for (JsonNode violation : error.path("violations")) {
            violations.add(new Violation(
                    violation.path("propertyPath").asText(), violation.path("message").asText()));
        }
        Integer retryAfter = response.headers()
                .firstValue("Retry-After")
                .filter(value -> value.matches("\\d{1,9}"))
                .map(Integer::valueOf)
                .orElse(null);
        String message = error.path("detail").asText("The API answered with the status " + response.statusCode() + ".");

        return ApiException.of(message, response.statusCode(), violations, retryAfter);
    }

    /** The time to wait before another attempt, or null when it is useless or not safe. */
    private static @Nullable Duration delay(
            String method, @Nullable Integer status, ShiplicoException error, int attempt) {
        if (status != null && status == 429 && error instanceof ApiException refusal) {
            Integer seconds = refusal.retryAfter();
            int delay = seconds == null ? 1 : seconds;

            return delay <= MAX_DELAY ? Duration.ofSeconds(delay) : null;
        }

        // A creation can succeed without an answer, so a second one would make a duplicate.
        boolean isSafe = !"POST".equals(method) && (status == null || status >= 500);

        return isSafe ? Duration.ofMillis(500L << attempt) : null;
    }

    private static <T> T read(String content, Class<T> type) {
        try {
            return JSON.readValue(content, type);
        } catch (JsonProcessingException exception) {
            throw new ApiConnectionException("The answer of the API is not readable.", exception);
        }
    }

    private static <T> T convert(JsonNode node, Class<T> type) {
        try {
            return JSON.treeToValue(node, type);
        } catch (JsonProcessingException exception) {
            throw new ApiConnectionException("The answer of the API is not readable.", exception);
        }
    }
}
