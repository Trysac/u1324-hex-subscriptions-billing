package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent.SubscriptionCancelled;
import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent.SubscriptionPlanChanged;
import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent.SubscriptionStarted;
import io.github.trysac.hex_subscriptions_billing.domain.exception.SubscriptionStateException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * The subscription aggregate: one customer on one plan for one billing period.
 *
 * <p>The aggregate enforces its own invariants: a subscription is created active on a plan, moves
 * to a different plan only while active, and accepts exactly one cancellation, after which it is
 * immutable. Every state change returns a new aggregate carrying the {@link DomainEvent} it raised;
 * the previous instance is untouched.
 */
public final class Subscription {

  private final SubscriptionId id;
  private final Plan plan;
  private final BillingPeriod period;
  private final boolean active;
  private final List<DomainEvent> events;

  private Subscription(
      SubscriptionId id,
      Plan plan,
      BillingPeriod period,
      boolean active,
      List<DomainEvent> events) {
    this.id = Objects.requireNonNull(id, "id");
    this.plan = Objects.requireNonNull(plan, "plan");
    this.period = Objects.requireNonNull(period, "period");
    this.active = active;
    this.events = List.copyOf(events);
  }

  /**
   * Starts a subscription on a plan for a period.
   *
   * @param id the identity of the new subscription
   * @param plan the plan subscribed to
   * @param period the billing period the subscription covers
   * @return an active subscription that raised {@link SubscriptionStarted}
   */
  public static Subscription start(SubscriptionId id, Plan plan, BillingPeriod period) {
    return new Subscription(id, plan, period, true, List.of(new SubscriptionStarted(id, plan)));
  }

  /**
   * Moves the subscription to another plan, effective on a day of its period.
   *
   * @param newPlan the plan the customer wants, priced differently from the current one
   * @param effectiveDate the day the change takes effect, inside the period
   * @return a new subscription on {@code newPlan} that raised {@link SubscriptionPlanChanged}
   * @throws SubscriptionStateException when the subscription is cancelled
   */
  public Subscription changeTo(Plan newPlan, LocalDate effectiveDate) {
    Objects.requireNonNull(newPlan, "newPlan");
    Objects.requireNonNull(effectiveDate, "effectiveDate");
    requireActive();
    if (!period.contains(effectiveDate)) {
      throw new io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException(
          "date_outside_period",
          "date "
              + effectiveDate
              + " is outside "
              + period.start()
              + " to "
              + period.endInclusive());
    }
    PlanChange change = PlanChange.between(plan, newPlan);
    return new Subscription(
        id, newPlan, period, true, append(new SubscriptionPlanChanged(id, change, effectiveDate)));
  }

  /**
   * Ends the subscription, effective on a day of its period.
   *
   * @param effectiveDate the day the cancellation takes effect, inside the period
   * @return a cancelled subscription that raised {@link SubscriptionCancelled}
   * @throws SubscriptionStateException when the subscription is already cancelled
   */
  public Subscription cancel(LocalDate effectiveDate) {
    Objects.requireNonNull(effectiveDate, "effectiveDate");
    requireActive();
    if (!period.contains(effectiveDate)) {
      throw new io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException(
          "date_outside_period",
          "date "
              + effectiveDate
              + " is outside "
              + period.start()
              + " to "
              + period.endInclusive());
    }
    return new Subscription(
        id, plan, period, false, append(new SubscriptionCancelled(id, plan, effectiveDate)));
  }

  /**
   * Returns the identifier of the subscription.
   *
   * @return the identity
   */
  public SubscriptionId id() {
    return id;
  }

  /**
   * Returns the plan currently in force.
   *
   * @return the current plan
   */
  public Plan plan() {
    return plan;
  }

  /**
   * Returns the billing period the subscription covers.
   *
   * @return the billing period
   */
  public BillingPeriod period() {
    return period;
  }

  /**
   * Tells whether the subscription accepts further changes.
   *
   * @return {@code true} while the subscription is active
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Returns the events raised so far, in order.
   *
   * @return the pending domain events
   */
  public List<DomainEvent> events() {
    return events;
  }

  private List<DomainEvent> append(DomainEvent event) {
    var copy = new java.util.ArrayList<>(events);
    copy.add(event);
    return List.copyOf(copy);
  }

  private void requireActive() {
    if (!active) {
      throw new SubscriptionStateException(
          "subscription_not_active",
          "subscription " + id.value() + " is cancelled and accepts no further change");
    }
  }
}
