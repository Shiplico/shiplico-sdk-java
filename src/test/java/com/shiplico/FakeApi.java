package com.shiplico;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/** A local server that gives prepared answers and keeps the requests. */
final class FakeApi implements AutoCloseable {
    static final String ORDER =
            """
            {"@id": "/orders/1001", "@type": "Order", "id": "1001", "reference": "CMD-1001", "status": "blocked",
             "problems": [{"@type": "Problem", "code": "phone_missing", "field": "Phone", "expected": "A number that works",
                           "action": "Ask the buyer for the number.", "blocking": true}],
             "parcels": ["/parcels/K7M2PQ9XWA"], "placedAt": "2027-01-15T10:30:00+01:00", "importedAt": "2027-01-15T10:31:00+01:00"}
            """;

    record Request(String method, String path, Map<String, List<String>> headers, String body) {}

    private record Answer(int status, String body, Map<String, String> headers) {}

    final List<Request> requests = new ArrayList<>();
    final List<Duration> delays = new ArrayList<>();
    private final Deque<Answer> answers = new ArrayDeque<>();
    private final HttpServer server;

    FakeApi() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            requests.add(new Request(
                    exchange.getRequestMethod(), exchange.getRequestURI().toString(), exchange.getRequestHeaders(), body));
            Answer answer = answers.remove();
            answer.headers().forEach(exchange.getResponseHeaders()::set);
            byte[] content = answer.body().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(answer.status(), content.length == 0 ? -1 : content.length);
            exchange.getResponseBody().write(content);
            exchange.close();
        });
        server.start();
    }

    FakeApi answer(int status, String body) {
        return answer(status, body, Map.of());
    }

    FakeApi answer(int status, String body, Map<String, String> headers) {
        answers.add(new Answer(status, body, headers));

        return this;
    }

    ShiplicoClient client() {
        return ShiplicoClient.builder("shiplico_test")
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/")
                .locale("fr")
                .sleep(delays::add)
                .build();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
