# 3. Chosen adapters

Date: 2026-06-01

## Status

Accepted

## Context

The hexagon needs at least one adapter per port to be runnable and testable: a subscription store,
a plan catalogue, an event publisher and an inbound entry point. The spec rules out payment
providers, taxes, invoices and a UI, and the library must stay a single Maven module with no
framework dependency.

## Decision

Ship in-memory adapters and a framework-free inbound facade:

- `adapters.persistence.InMemorySubscriptionRepository` and `InMemoryPlanCatalogue` implement the
  outbound ports with plain maps.
- `adapters.messaging.InMemoryDomainEventPublisher` collects published domain events in a list.
- `adapters.web.SubscriptionFacade` is the inbound adapter: it takes plain text and numbers, so any
  web framework (or a test) can drive the use cases without knowing the domain types.
- `bootstrap.Bootstrap.withPlans(...)` wires the four together.

No Spring, no database, no message broker: the adapters exist so the hexagon runs and the ports are
exercised both ways. A production entry point can replace any of them without touching the domain
or the application layer.

## Consequences

- `make ci` passes offline; nothing needs Docker or a reachable service.
- The in-memory adapters are not durable and not concurrent-safe beyond their own methods; that is
  acceptable because they are demos and test doubles, not production storage.
- The facade returns strings, which keeps it framework-free at the cost of typed responses.
