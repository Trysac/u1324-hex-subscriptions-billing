# Architecture

## Purpose

`io.github.trysac:hex-subscriptions-billing` models subscriptions and billing with DDD in pure Java
21: plans, proration and plan changes as value objects and policies, inside a hexagonal
architecture.

## Shape

One Maven module; the four layers are top-level packages under the base package:

```text
caller code --> io.github.trysac.hex_subscriptions_billing
    +-- domain      pure Java 21: Money, BillingPeriod, Plan, sealed PlanChange, Proration,
    |               ProrationPolicy, the Subscription aggregate and its sealed DomainEvent records.
    |               Imports nothing outside java.*.
    +-- application the use cases Subscribe, ChangePlan and CancelSubscription, plus the outbound
    |               ports (SubscriptionRepository, PlanCatalogue, DomainEventPublisher) as
    |               interfaces. Imports only the domain and the JDK.
    +-- adapters    inbound and outbound: a framework-free web facade (SubscriptionFacade), an
    |               in-memory subscription store, an in-memory plan catalogue and an in-memory
    |               event publisher. Import application and domain only.
    +-- bootstrap  wiring: Bootstrap.withPlans(...) assembles the hexagon with its adapters.
```

- **Dependencies point inward**: domain knows nothing, application knows the domain, adapters and
  bootstrap know both. The ArchUnit tests in `src/test/.../architecture` enforce it (domain purity,
  inward dependencies, ports are interfaces, adapters never called by domain or application).
- **Domain**: aggregates enforce their invariants in their own methods (`Subscription` is created
  active, changes plan only while active, accepts one cancellation), value objects are immutable
  records that validate in the compact constructor, and state changes raise the sealed
  `DomainEvent` records.
- **Errors**: invalid input throws a `SubscriptionsBillingException` subclass carrying a stable
  machine-readable code; null arguments throw `NullPointerException`. The library never prints or
  exits.
- **Side effects**: none in the domain and the use cases; every effect goes through an outbound
  port, so tests use hand-written fakes and the shipped adapters are in-memory.

## Quality contract

`scripts/Check.java` is the single definition of the gates; `fabrica.json` tells the factory and CI
how to run it. See [TESTING.md](TESTING.md).

## Decisions

Architecture decisions are recorded in [decisions/](decisions/) as numbered ADRs.
