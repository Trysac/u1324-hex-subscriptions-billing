# Domain model

This document is the domain guide (in English, despite the file name): the ubiquitous language, the
invariants of each aggregate and the context map.

## Ubiquitous language

| Term | Meaning |
| --- | --- |
| **Plan** | A stable code plus a monthly price. A plan of `0.00` is a free plan. |
| **Money** | An amount in one currency, always kept at scale 2, rounded `HALF_EVEN`. Amounts of different currencies are never combined. |
| **Billing period** | A first day and a length in days; days are numbered 1 to `days()`, both ends included. |
| **Settled days** | The days a plan change on day `d` of an `n`-day period settles: `n - d + 2`, capped at `n`. The change day is settled twice, credited on the old plan and charged on the new one. |
| **Proration** | The two lines of a plan change: the credit for the old plan and the charge for the new one, each rounded half-even on its own; the net is `charge - credit`. |
| **Plan change** | A sealed move between plans: `Upgrade` (price rises), `Downgrade` (price falls) or `Cancel`. |
| **Subscription** | The aggregate: one customer on one plan for one billing period, active until cancelled. |
| **Domain event** | Something that happened in the domain: `SubscriptionStarted`, `SubscriptionPlanChanged`, `SubscriptionCancelled`. |

## Aggregates and invariants

### Subscription

Root: `domain.model.Subscription`, identified by `SubscriptionId`.

Invariants, enforced in the aggregate's own methods:

1. A subscription always has an identity, a plan and a billing period; none is ever null.
2. `Subscription.start` creates an active subscription and raises `SubscriptionStarted`.
3. `changeTo` is allowed only while active, only for a differently priced plan (a `PlanChange`),
   and only for a date inside the period; it returns a new aggregate that raised
   `SubscriptionPlanChanged` and leaves the original untouched.
4. `cancel` is allowed exactly once, only while active and only for a date inside the period; it
   returns a cancelled aggregate that raised `SubscriptionCancelled`. A cancelled subscription
   throws `SubscriptionStateException` (`subscription_not_active`) on any further change.
5. Events are carried by the aggregate until a use case publishes them through the
   `DomainEventPublisher` port.

### Value objects

- `Money`: scale 2, `HALF_EVEN`, bounded magnitude, never negative in a plan price; mixing
  currencies throws `CurrencyMismatchException`.
- `BillingPeriod`: length 1 to 366 days; `monthly(YearMonth)` covers the whole month, so
  `2028-02-29` is day 29 of a 29-day period.
- `Plan` / `Plan.Code`: price zero or positive, code 1-32 characters of `[A-Za-z0-9_-]`.
- `PlanChange`: sealed to `Upgrade`, `Downgrade`, `Cancel`; an upgrade must raise the price, a
  downgrade must lower it.
- `Proration`: two non-negative lines in one currency, `0 <= settledDays <= periodDays`.

## Context map

One bounded context, `Subscriptions & billing`:

```text
        inbound (driving)                 outbound (driven)
  caller --> SubscriptionFacade --> use cases --> SubscriptionRepository
  (web, tests)  (adapters.web)   (application)      (adapters.persistence, in memory)
                                     |          --> PlanCatalogue (adapters.persistence)
                                     |          --> DomainEventPublisher
                                                     (adapters.messaging, in memory)
```

- The context owns plans, proration and the subscription lifecycle. Payment providers, taxes,
  invoices as documents and any UI are outside the context and outside the scope of this library.
- The ports are the context's open interfaces; every adapter is replaceable without touching the
  domain or the use cases.

See [ARCHITECTURE.md](ARCHITECTURE.md) for the layer rules and [decisions/](decisions/) for the
design decisions.
