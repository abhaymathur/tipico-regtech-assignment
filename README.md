# Regulatory Technology Login Processing Service

An event-driven Java service that processes login events for regulatory reporting. It consumes login events from Kafka, forwards them to an external tracking service over REST, persists the processing outcome, and publishes a result event back to Kafka.

## Features

- Kafka consumer for login events with manual offset acknowledgement
- Idempotent processing keyed by message ID: already-processed events are skipped
- REST integration with an external tracking service, including configurable retries with backoff and timeouts
- Persistence of processing records with Spring Data JPA
- Result events published to a Kafka topic with an idempotent producer
- Health and metrics endpoints via Spring Boot Actuator
- Structured error handling with dedicated exception types for tracking and publishing failures

## Tech stack

- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation, Actuator, WebFlux)
- Apache Kafka (Spring for Apache Kafka)
- PostgreSQL in production configuration, H2 available on the runtime classpath
- Maven (wrapper included)
- JUnit 5, Mockito, AssertJ, WireMock, and Testcontainers for tests; JaCoCo for coverage

## Architecture

The code follows a ports-and-adapters (hexagonal) layout under `login_processing_service`:

- `application` – core processing service orchestrating the flow
- `domain` – domain model and repository ports
- `adapter/in` – inbound Kafka listener
- `adapter/out` – outbound adapters for the tracking REST client, Kafka result publishing, and JPA persistence
- `config` – Kafka, HTTP client, and application configuration

Processing flow: a login event is consumed from Kafka, checked against previously processed message IDs, sent to the tracking service, stored, and a result event is published before the offset is acknowledged.

## Build and test

```bash
./mvnw clean verify
```

## Run

The service expects a reachable Kafka broker, a database, and the external tracking service. Configuration lives in `src/main/resources/application.yaml` and can be overridden with environment variables such as `KAFKA_BOOTSTRAP_SERVERS`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `TRACKING_BASE_URL`, `TRACKING_USERNAME`, and `TRACKING_PASSWORD`.

```bash
./mvnw spring-boot:run
```

Actuator endpoints are exposed under `/actuator` (health and metrics).

## Project structure

```text
src/main/java/.../login_processing_service/
  adapter/       inbound Kafka listener and outbound adapters
  application/   core processing service
  config/        Kafka, HTTP, and application configuration
  domain/        domain model and ports
src/main/resources/
  application.yaml
src/test/java/   unit and integration tests
```
