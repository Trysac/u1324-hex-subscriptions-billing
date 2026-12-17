# Testing

## Running

```sh
mvn test
```

The provided test source uses JUnit 5. `make ci` is the repository gate described in the README.

## Policy

- Tests are JUnit 5 classes under `src/test/java` in the same package as the code they exercise.
- The included adapter test uses `assertEquals` and `assertThrows` and imports domain events and `Money`; assertions are on observable results and thrown exceptions.
- The visible test is deterministic: it uses the in-memory adapter and does not call a network, wall clock or external service.

## Tiers

The provided source tree contains one plain JUnit 5 tier under `src/test/java`. No Docker, external-service, tagged conformance or property-based test files are present in the provided source.

## Layout

Tests live in `src/test/java/` in the library's package. The provided tree contains `io/github/trysac/hex_subscriptions_billing/adapters/messaging/InMemoryDomainEventPublisherTest.java`, which tests the in-memory event publisher adapter.
