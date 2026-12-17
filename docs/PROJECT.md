# Project record

## Objective

Model subscriptions and billing with domain-driven design in pure Java 21: plans, proration and plan changes as value objects and policies.

## Scope

In scope:

- One Maven module; the four hexagonal layers are top-level packages under `io.github.trysac.hex_subscriptions_billing`: `domain`, `application`, `adapters` and `bootstrap`.
- Domain: `Money`, `BillingPeriod`, `Plan`, sealed `PlanChange`, `Proration`, `ProrationPolicy`, the `Subscription` aggregate, `SubscriptionId` and the sealed `DomainEvent` records.
- Application: the use cases `Subscribe`, `ChangePlan`, `CancelSubscription` and the outbound ports `SubscriptionRepository`, `PlanCatalogue`, `DomainEventPublisher`.
- Adapters: the framework-free `SubscriptionFacade`, `InMemorySubscriptionRepository`, `InMemoryPlanCatalogue` and `InMemoryDomainEventPublisher`.
- Bootstrap: `Bootstrap.withPlans(Plan...)`, which wires the in-memory application.
- Acceptance: proration edge cases with hand-computed values, `Money` scale and currency checks, the sealed `PlanChange`, and an ArchUnit rule that the domain imports nothing outside `java.*`.

Out of scope:

- Payment providers, taxes, invoices as documents, and a UI.
- Network I/O, database persistence, message brokers and remote services.
- Any runtime dependency outside the Java standard library.

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 2291698 / 317946 |
| Hours (human) | pending measurement |
| Cost (USD) | 1.3524 |

## Factory run u1324 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | deepseek-v4.1-flash-1017 | yes | 6547 | 127908 | 0 | 0 | 0.1555 |
| 2026-12-17 | generation | deepseek-v4.1-flash-1017 | yes | 1179 | 107810 | 0 | 5376 | 0.1298 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 76422 | 16516 | 0 | 179648 | 0.2264 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 56350 | 1091 | 0 | 165632 | 0.1268 |
| 2026-12-17 | fix-3 | glm-5.3 | no | 35317 | 1226 | 0 | 33664 | 0.0636 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 153429 | 26743 | 0 | 599168 | 0.0817 |
| 2026-12-17 | fix-4 | glm-5.3 | no | 172173 | 22834 | 0 | 784512 | 0.5455 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 22281 | 13818 | 0 | 0 | 0.0233 |

Total: $1.3524. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-3 |
| Generation model | deepseek-v4.1-flash-1017 |
| Generation effort | high |
| Fix rounds | 0 |
| Elapsed (queue to ready) | 881.0 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint ok, semgrep ok, tests failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint failed |
| 2 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 3 | format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 4 | format ok, lint failed |
