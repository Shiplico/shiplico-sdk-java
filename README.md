# Shiplico Java SDK

[![CI](https://github.com/Shiplico/shiplico-sdk-java/actions/workflows/ci.yml/badge.svg)](https://github.com/Shiplico/shiplico-sdk-java/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/Shiplico/shiplico-sdk-java)](LICENSE)

The Shiplico Java library calls the API of Shiplico from a server written in Java or in Kotlin. It covers the two parts of a delivery:

- **At the checkout**: it lists the carriers of the shop, with the delay and the price for each buyer.
- **After the payment**: it sends the orders, then reads their problems, their parcels and their tracking numbers.

It also finds the pickup points and checks the signature of the webhooks.

The API cannot create a label: a person confirms each batch in Shiplico.

## Requirements

- Java 17 or later.
- A Shiplico plan that includes the API: Pro, Business or Scale.

Do not use the library in an Android application. The key opens the whole shop, so it must stay on your server.

## Installation

### Maven users

```xml
<dependency>
    <groupId>com.shiplico</groupId>
    <artifactId>shiplico-sdk-java</artifactId>
    <version>0.1.0</version>
</dependency>
```

### Gradle users

```groovy
dependencies {
    implementation 'com.shiplico:shiplico-sdk-java:0.1.0'
}
```

## Usage

Create a key under **API keys** in Shiplico.

```java
import com.shiplico.ShiplicoClient;
import com.shiplico.model.Order;
import com.shiplico.model.OrderParams;
import com.shiplico.model.Recipient;

ShiplicoClient shiplico = ShiplicoClient.builder(System.getenv("SHIPLICO_KEY")).build();

Order order = shiplico.orders().send("1001", OrderParams.builder("CMD-1001")
        .deliveryMode("Express")
        .weight("1.6")
        .weightUnit("kg")
        .recipient(Recipient.builder()
                .name("Alix Exemple")
                .line1("1 rue des Essais")
                .postalCode("76600")
                .city("Le Havre")
                .country("FR")
                .email("client@example.com")
                .build())
        .build());

order.problems().forEach(problem -> System.out.println(problem.field() + ": " + problem.action()));
```

One client can serve several threads.

## Kotlin

The library says which values can be `null`, so Kotlin checks them:

```kotlin
val shiplico = ShiplicoClient.builder(key).build()

for (parcel in shiplico.parcels().list(mapOf("status" to "labelled"))) {
    println("${parcel.order} ${parcel.trackingNumber ?: "no number"}")
}
```

## Checkout

The merchant chooses the delivery modes, their countries and their prices under **Delivery modes** in Shiplico. Your checkout shows the ones that go to the buyer. The weight is in grams, and the amounts are in cents.

```java
for (DeliveryMode mode : shiplico.deliveryModes().list()) {
    Integer price = mode.priceFor("CH", "8001", 800, 4500);
    if (price != null) {
        // "Express delivery", "DHL Express", "1 to 2 working days", 2990
        System.out.println(mode.name() + " " + mode.carrierName() + " " + mode.description() + " " + price);
    }
}
```

`priceFor()` gives `null` when the mode does not go to the country, or when the cart is too heavy. The price is 0 when the goods reach the amount of the free delivery. The postal code tells the French overseas territories apart, because each one has its own prices. Show only the modes in the currency of the cart.

Keep a copy of the list, so the checkout does not wait for the API. The [webhook](#webhooks) `delivery_modes.updated` tells you when to read it again. When the buyer pays, send the `name` of the mode in the field `deliveryMode` of the order: Shiplico then knows the carrier and the service of the label.

The price does not include the customs duties of the destination country.

## Orders

`send()` creates the order, or updates it if it exists. The first argument is the identifier of the order in your shop, without a slash. You can send the same order twice: the second call changes nothing.

```java
Order order = shiplico.orders().retrieve("1001");
```

An order that is in a batch, has a label or is excluded cannot change: `send()` throws a `ConflictException`.

### Pickup points

When the buyer chose a service with a pickup point, find the points near their address. The weight is in grams.

```java
List<PickupPoint> points = shiplico.pickupPoints().list(Map.of(
        "deliveryMode", "Pickup point",
        "country", "FR",
        "postalCode", "76600",
        "weight", 1600));

shiplico.orders().send("1001", OrderParams.builder("CMD-1001")
        .deliveryMode("Pickup point")
        .recipient(recipient)
        .pickupPoint(points.get(0).id())
        .pickupNetwork(points.get(0).network())
        .build());
```

The delivery mode is the one of your shop. A delivery rule in Shiplico must link it to a service with a pickup point. Some carriers do not give the position of the points.

### Customs

A parcel that leaves the European Union needs a customs declaration. Send the articles of the order, and Shiplico makes the declaration. The prices are in cents, without the taxes. The weight is the one of one unit, in grams.

```java
shiplico.orders().send("1002", OrderParams.builder("CMD-1002")
        .recipient(recipient)
        .currency("EUR")
        .shippingPrice(1290)
        .articles(List.of(Article.builder("Soap")
                .quantity(2)
                .unitPrice(650)
                .reference("SOAP")
                .weight(100)
                .hsCode("340111")
                .origin("FR")
                .build()))
        .build());
```

`hsCode` and `origin` are optional. When they are missing, the merchant fills them in once for each `reference`. Shiplico does not keep the articles of the other orders.

## Parcels

```java
for (Parcel parcel : shiplico.parcels().list(Map.of("status", "labelled", "labelledAt[after]", "2027-01-01"))) {
    System.out.println(parcel.order() + " " + parcel.trackingNumber());
}
```

When `parcel.simulated()` is `true`, the label is a specimen: do not send its number to the buyer.

## Lists

A `for` or `stream()` goes through all the pages and asks for them one by one. To read one page only, use its items:

```java
Page<Order> page = shiplico.orders().list(Map.of("status", "blocked", "page", 2, "itemsPerPage", 100));

System.out.println(page.totalItems());
System.out.println(page.items());
```

## Webhooks

Add an address under **Webhooks** in Shiplico, or with the API. The secret is given only once:

```java
String secret = shiplico.webhookEndpoints()
        .create("https://www.my-shop.com/shiplico", List.of(WebhookEvent.LABEL_CREATED))
        .secret();
```

On the page that receives the messages, check the signature before you trust the content. Give the body exactly as you received it:

```java
@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    try {
        WebhookEvent event = Webhook.constructEvent(
                request.getInputStream().readAllBytes(), request::getHeader, secret);

        if (event.type().equals(WebhookEvent.LABEL_CREATED)) {
            System.out.println(event.data().path("trackingNumber").asText());
        }
        response.setStatus(204);
    } catch (SignatureVerificationException exception) {
        response.setStatus(401);
    }
}
```

The same message can arrive twice. Its `event.id()` stays the same, so save it and ignore the second one.

## Handling errors

Every exception extends `ShiplicoException`, which is unchecked.

| Exception | Cause |
| --- | --- |
| `InvalidRequestException` | A field is unknown, too long or badly written. `violations()` names the fields |
| `AuthenticationException` | The key is missing, unknown or revoked |
| `PermissionException` | The plan of the shop does not include the API |
| `NotFoundException` | The shop has no such order, parcel or address |
| `ConflictException` | The order cannot change any more, or the shop has too many webhook addresses |
| `RateLimitException` | The shop made more than 600 calls in one minute. `retryAfter()` gives the seconds to wait |
| `ApiException` | Another error of the API. It is also the parent of the exceptions above |
| `ApiConnectionException` | The API did not answer |
| `SignatureVerificationException` | A webhook does not come from Shiplico, or it is too old |

## Configuration

```java
ShiplicoClient shiplico = ShiplicoClient.builder(key)
        .locale("fr")
        .maxRetries(3)
        .timeout(Duration.ofSeconds(10))
        .httpClient(HttpClient.newBuilder().proxy(proxy).build())
        .build();
```

- `locale` is the language of the problems: `en` or `fr`.
- `maxRetries` is the number of new attempts after a network failure, an error of the server or a 429 answer that asks for 10 seconds at most. The default is 2. The creation of a webhook address is not sent again after a failure, because it could make a duplicate.
- `timeout` is the time to wait for an answer. The default is 30 seconds.
- `httpClient` is your own `java.net.http.HttpClient`.

## Documentation

The documentation of Shiplico describes each field of the API and each event of the webhooks, on the pages **API** and **Webhooks**.

## Development

```bash
mvn verify
```

### Release

The commits follow [Conventional Commits](https://www.conventionalcommits.org/). To publish a version, merge `main` into `stable`:

```bash
git switch stable
git merge main
git push
```

GitHub runs the tests, then chooses the number from the commits: `fix` changes `0.0.1`, `feat` changes `0.1.0`, and `feat!` changes `1.0.0`. It writes the changelog, creates the release and publishes the package on Maven Central.

## License

The library is available under the [MIT License](LICENSE).
