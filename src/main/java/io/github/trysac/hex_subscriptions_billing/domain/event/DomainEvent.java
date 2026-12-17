package io.github.trysac.hex_subscriptions_billing.domain.event;

/**
 * A domain event raised by the subscription aggregate.
 *
 * <p>Sealed to the three events of the subscription lifecycle, so a pattern-matching switch over it
 * is exhaustive without a default branch.
 */
public sealed interface DomainEvent
    permits DomainEvent.SubscriptionStarted,
        DomainEvent.SubscriptionPlanChanged,
        DomainEvent.SubscriptionCancelled {

  /**
   * The subscription the event is about.
   *
   * @return the identifier of the subscription
   */
  io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId subscriptionId();

  /**
   * A subscription started on a plan.
   *
   * @param subscriptionId the subscription that started
   * @param plan the plan it started on
   */
  record SubscriptionStarted(
      io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId subscriptionId,
      io.github.trysac.hex_subscriptions_billing.domain.model.Plan plan)
      implements DomainEvent {}

  /**
   * A subscription moved from one plan to another.
   *
   * @param subscriptionId the subscription that changed
   * @param change the plan change
   * @param effectiveDate the day the change takes effect
   */
  record SubscriptionPlanChanged(
      io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId subscriptionId,
      io.github.trysac.hex_subscriptions_billing.domain.model.PlanChange change,
      java.time.LocalDate effectiveDate)
      implements DomainEvent {}

  /**
   * A subscription ended.
   *
   * @param subscriptionId the subscription that ended
   * @param plan the plan it was on
   * @param effectiveDate the day it ended
   */
  record SubscriptionCancelled(
      io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId subscriptionId,
      io.github.trysac.hex_subscriptions_billing.domain.model.Plan plan,
      java.time.LocalDate effectiveDate)
      implements DomainEvent {}
}
