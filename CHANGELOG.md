# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Add hex-subscriptions-billing: pure Java 21 domain (Money at scale 2 with CurrencyMismatchException, BillingPeriod, sealed PlanChange, ProrationPolicy), the Subscribe, ChangePlan and CancelSubscription use cases with their ports, in-memory adapters, bootstrap wiring and ArchUnit rules keeping the hexagonal layers inward.
- Initial project structure from the factory utility template.
