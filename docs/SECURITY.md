# Security notes

## Threat model

`io.github.trysac:hex-subscriptions-billing` is a pure Java library with no network, file, shell, database or deserialization I/O. The shipped adapters are in-memory.

**Defended**

- Input is bounded and validated in the domain: `Money` scale `2` and `HALF_EVEN`, maximum amount `1000000000.00`, at most `64` text characters and `13` integer digits; `BillingPeriod` at most `366` days; `Plan.Code` at most `32` characters with `[A-Za-z0-9_-]`; `SubscriptionId` at most `64` non-blank characters.
- Mixed currencies never combine silently: `Money` and `Proration` throw `CurrencyMismatchException` (`currency_mismatch`).
- The aggregate enforces its lifecycle: a cancelled subscription rejects further change or cancellation with `SubscriptionStateException` (`subscription_not_active`); a date outside the period throws `InvalidInputException` (`date_outside_period`).
- Error messages truncate echoed untrusted input to `SubscriptionsBillingException.MAX_ECHOED_INPUT` (`200`) characters.
- Null arguments fail fast with `NullPointerException`; invalid domain values fail with a `SubscriptionsBillingException` carrying a stable code.

**Not defended**

- Authentication, authorization, tenancy, rate limiting and audit logging: the library has no entry point, transport or user model.
- Confidentiality, integrity and transport security: there is no TLS, encryption, secret storage or remote call.
- Persistence and recovery: `InMemorySubscriptionRepository`, `InMemoryPlanCatalogue` and `InMemoryDomainEventPublisher` lose all state when the process exits.
- Transactions and concurrent coordination: the repository uses a `ConcurrentHashMap` per operation, but `InMemoryDomainEventPublisher` appends to an `ArrayList` and is not synchronized.
- Payment, tax, invoice-document and UI security: these are out of scope.
- Calendar validation in `SubscriptionFacade`: `YearMonth.of` and `LocalDate.of` can throw `java.time.DateTimeException` before the domain sees the value.

## Publishing

Releases are git tags; publishing to Maven Central needs a namespace account and a signing key, which are never stored in the repository.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
