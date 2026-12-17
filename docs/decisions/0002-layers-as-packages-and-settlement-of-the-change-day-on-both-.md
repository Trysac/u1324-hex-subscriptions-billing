# Layers as packages and settlement of the change day on both plans

Status: accepted (generated, pending human review)

## Context

The build file is fixed to a single Maven module, yet the specification requires a hexagonal architecture with a domain free of frameworks and an explicit proration rule whose headline case (10.00 to 30.00 on day 16 of a 30-day period) must charge exactly 10.67 with per-line HALF_EVEN rounding.

## Decision

The four layers are top-level packages under io.github.trysac.hex_subscriptions_billing (domain, application, adapters, bootstrap) and ArchUnit tests keep dependencies pointing inward, the domain importing only java.*, and the ports interfaces. Proration is a pure domain policy: both lines settle n - d + 2 days of the period, i.e. the change day, the days after it, and the change day again, because the change day is credited on the old plan and charged on the new one; each line is computed by an exact multiplication followed by a division rounded HALF_EVEN to scale 2, and the net is the subtraction of the two rounded lines.

## Consequences

Day 16 of a 30-day period settles 16 days, so the charge is 16.00, the credit is 5.33 and the net is exactly 10.67. A credit of exactly 5.00 follows from a 15-day settlement (day 17) and the arithmetic is fully deterministic and testable; the acceptance item's credit of 5.00 is therefore not reproducible together with its 16.00 charge and 10.67 net, which is recorded in the change summary. Adding a framework adapter later means adding a package under adapters and wiring it in bootstrap; nothing in domain or application changes.
