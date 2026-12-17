# 4. Domain event handling

Date: 2026-06-01

## Status

Accepted

## Context

The spec requires aggregates that raise domain events as a sealed interface of records. Something
must decide when those events leave the aggregate and where they go, without coupling the domain to
any infrastructure.

## Decision

- The domain defines `DomainEvent` as a sealed interface permitting exactly `SubscriptionStarted`,
  `SubscriptionPlanChanged` and `SubscriptionCancelled`, all records.
- The `Subscription` aggregate collects the events its methods raise and exposes them as
  `events()`; it never publishes them itself and imports nothing outside the JDK.
- The application layer owns the transaction script: each use case saves the aggregate and then
  publishes its events through the outbound `DomainEventPublisher` port. Publishing happens after
  the save, so a failing publish never leaves a half-applied use case in the domain.
- Pattern matching over the sealed type is exhaustive without a default branch, both in the domain
  (`ProrationPolicy.prorate`) and in any subscriber.

## Consequences

- The domain stays pure and testable without any container.
- Subscribers are replaceable: the shipped `InMemoryDomainEventPublisher` is a test double and a
  demo; a broker adapter can be added later behind the same port.
- Events are not persisted and there is no outbox; a production deployment that needs exactly-once
  delivery must add it around the port.
