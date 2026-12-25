# Shiplico Java library

[![CI](https://github.com/Shiplico/shiplico-java/actions/workflows/ci.yml/badge.svg)](https://github.com/Shiplico/shiplico-java/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/Shiplico/shiplico-java)](LICENSE)

The Shiplico Java library calls the API of Shiplico from a server written in Java or in Kotlin. It sends the orders of a shop, then reads their problems, their parcels and their tracking numbers. It also checks the signature of the webhooks.

The API cannot create a label: a person confirms each batch in Shiplico.

## Requirements

- Java 17 or later.
- A Shiplico plan that includes the API: Pro, Business or Scale.

Do not use the library in an Android application. The key opens the whole shop, so it must stay on your server.

## Installation

The library is not on Maven Central yet, so build it from GitHub first:

```bash
git clone --branch v0.1.0 https://github.com/Shiplico/shiplico-java
mvn --file shiplico-java install
```

### Maven users

```xml
<dependency>
    <groupId>com.shiplico</groupId>
    <artifactId>shiplico-java</artifactId>
    <version>0.1.0</version>
</dependency>
```

### Gradle users

```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation 'com.shiplico:shiplico-java:0.1.0'
}
```
