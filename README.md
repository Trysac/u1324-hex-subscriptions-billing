# hex-subscriptions-billing

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![CI](https://github.com/Trysac/u1324-hex-subscriptions-billing/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u1324-hex-subscriptions-billing/actions/workflows/ci.yml)

Subscriptions and billing with DDD in pure Java 21: plans, proration and plan changes as value objects and policies

## Problem

Proration code is full of off-by-one-day and rounding errors. This library models money, billing periods and plan changes as immutable value objects and policies. A plan change on day `d` of an `n`-day period settles `min(n, n - d + 2)` days: the change day is credited on the old plan and charged on the new one. Each line is rounded `HALF_EVEN` after an exact multiplication, so a change from a `10.00 USD` plan to a `30.00 USD` plan on day 16 of a 30-day period yields credit `5.33 USD`, charge `16.00 USD`, and net `10.67 USD`.

## Install

Build and install the artifact from a release tag with `mvn install`, then declare:

```xml
<dependency>
  <groupId>io.github.trysac</groupId>
  <artifactId>hex-subscriptions-billing</artifactId>
  <version>0.1.0</version>
</dependency>
```

Requires Java 21 or newer. There are no dependencies outside the standard library. The shipped adapters keep subscriptions, plans and events in memory; they do not persist, send or receive over a network.

## Usage

```java
import io.github.trysac.hex_subscriptions_billing.domain.model.*;
import io.github.trysac.hex_subscriptions_billing.application.*;
import io.github.trysac.hex_subscriptions_billing.bootstrap.Bootstrap;
import java.time.*;
var basic = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
var pro = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));
var p = new ProrationPolicy().prorate(PlanChange.between(basic, pro), BillingPeriod.monthly(YearMonth.of(2026, 6)), LocalDate.of(2026, 6, 16));
var app = Bootstrap.withPlans(basic, pro);
app.subscribe().subscribe(new Subscribe.Command(SubscriptionId.of("sub-1"), Plan.Code.of("basic-10"), YearMonth.of(2026, 6)));
var moved = app.changePlan().change(new ChangePlan.Command(SubscriptionId.of("sub-1"), Plan.Code.of("pro-30"), LocalDate.of(2026, 6, 16)));
```

The proration net is `10.67 USD`; the moved subscription uses the `pro-30` plan.

## Public API

- **Domain value objects**: `Money` keeps an amount at scale `2` and rounds `HALF_EVEN`; it rejects amounts above `1000000000.00`, parses at most `64` text characters, and throws `CurrencyMismatchException` (`currency_mismatch`) when currencies are mixed. `BillingPeriod` accepts `1` to `366` days, has `monthly(YearMonth)`, `contains`, `dayOfPeriod`, `daysRemaining` and `settledDays`. `SubscriptionId` accepts `1` to `64` non-blank characters. `Plan.Code` accepts `1` to `32` letters, digits, hyphens or underscores; `Plan` rejects a negative monthly price.
- **Plan changes and proration**: `PlanChange` is sealed to `Upgrade`, `Downgrade` and `Cancel`; `PlanChange.between` rejects two plans with the same monthly price (`plan_change_not_applicable`). `Proration` holds non-negative same-currency `credit` and `charge` lines, `settledDays` and `periodDays`; `net()` is `charge - credit`. `ProrationPolicy.prorate(PlanChange, BillingPeriod, LocalDate)` prices a change inside the period.
- **Aggregate**: `Subscription.start`, `changeTo` and `cancel` return new immutable instances carrying the sealed `DomainEvent` records `SubscriptionStarted`, `SubscriptionPlanChanged` and `SubscriptionCancelled`. A cancelled subscription rejects further change with `SubscriptionStateException` (`subscription_not_active`).
- **Use cases**: `Subscribe`, `ChangePlan` and `CancelSubscription` expose `Command` and `Result` records and depend on the ports `SubscriptionRepository`, `PlanCatalogue` and `DomainEventPublisher`.
- **Adapters and wiring**: `SubscriptionFacade` offers `subscribe(String,String,int,int)`, `changePlan(String,String,int,int,int)` and `cancel(String,int,int,int)` returning description strings. `Bootstrap.withPlans(Plan...)` returns an `App` containing the three use cases, the facade and an `InMemoryDomainEventPublisher`. The other shipped adapters are `InMemorySubscriptionRepository` and `InMemoryPlanCatalogue`.
- **Errors**: `SubscriptionsBillingException` is the base and carries a stable `code()`. `InvalidInputException` uses codes such as `invalid_money`, `invalid_plan`, `invalid_plan_code`, `invalid_period`, `invalid_subscription_id`, `date_outside_period`, `unknown_plan`, `unknown_subscription`, `invalid_proration`, `amount_out_of_range`, `plan_change_not_applicable` and `invalid_plan_change`. Null arguments throw `NullPointerException`; `SubscriptionFacade` also propagates `java.time.DateTimeException` for invalid calendar values passed to `YearMonth.of` or `LocalDate.of`.
- **Limits and options**: the only configuration is the list of `Plan` values passed to `Bootstrap.withPlans`. All stores are in-memory. `SubscriptionsBillingException.MAX_ECHOED_INPUT` is `200` characters. There is no persistence, no network transport, no payment provider, no tax or invoice document handling and no UI.

## Documentation

- [Architecture](docs/ARCHITECTURE.md) and [decisions](docs/decisions/)
- [Testing](docs/TESTING.md) and [security](docs/SECURITY.md)
- [Project record](docs/PROJECT.md) and [stack](docs/STACK.md)
- [Changelog](CHANGELOG.md) and [contributing guide](CONTRIBUTING.md)

## How to verify

Run `make ci` from the repository root. It runs the same gate as the factory and CI, and it must pass before a pull request.

## License

[MIT](LICENSE) (c) 2026 Miguel Gomez
