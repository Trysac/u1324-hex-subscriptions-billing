package io.github.trysac.hex_subscriptions_billing.adapters.web;

import io.github.trysac.hex_subscriptions_billing.application.CancelSubscription;
import io.github.trysac.hex_subscriptions_billing.application.ChangePlan;
import io.github.trysac.hex_subscriptions_billing.application.Subscribe;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

/**
 * Inbound adapter: a framework-free facade over the three use cases.
 *
 * <p>It takes plain text and numbers, so any web framework (or a test) can drive the hexagon
 * without knowing the domain types.
 */
public final class SubscriptionFacade {

  private final Subscribe subscribe;
  private final ChangePlan changePlan;
  private final CancelSubscription cancelSubscription;

  /**
   * Creates the facade.
   *
   * @param subscribe the use case that starts subscriptions
   * @param changePlan the use case that changes plans
   * @param cancelSubscription the use case that cancels subscriptions
   */
  public SubscriptionFacade(
      Subscribe subscribe, ChangePlan changePlan, CancelSubscription cancelSubscription) {
    this.subscribe = Objects.requireNonNull(subscribe, "subscribe");
    this.changePlan = Objects.requireNonNull(changePlan, "changePlan");
    this.cancelSubscription = Objects.requireNonNull(cancelSubscription, "cancelSubscription");
  }

  /**
   * Starts a subscription.
   *
   * @param id the identity of the new subscription
   * @param planCode the plan to subscribe to
   * @param year the year of the first billing month
   * @param month the month of the first billing month, 1 to 12
   * @return a description of the started subscription
   */
  public String subscribe(String id, String planCode, int year, int month) {
    var result =
        subscribe.subscribe(
            new Subscribe.Command(
                SubscriptionId.of(id), Plan.Code.of(planCode), YearMonth.of(year, month)));
    return "subscription "
        + result.subscription().id().value()
        + " started on "
        + result.subscription().plan().code().value();
  }

  /**
   * Moves a subscription to another plan.
   *
   * @param id the identity of the subscription
   * @param planCode the plan the customer wants
   * @param year the year of the effective day
   * @param month the month of the effective day
   * @param day the day of the effective day
   * @return a description of the change and its proration
   */
  public String changePlan(String id, String planCode, int year, int month, int day) {
    var result =
        changePlan.change(
            new ChangePlan.Command(
                SubscriptionId.of(id), Plan.Code.of(planCode), LocalDate.of(year, month, day)));
    return "subscription "
        + id
        + " moved to "
        + result.subscription().plan().code().value()
        + ", net "
        + result.proration().net();
  }

  /**
   * Cancels a subscription.
   *
   * @param id the identity of the subscription
   * @param year the year of the effective day
   * @param month the month of the effective day
   * @param day the day of the effective day
   * @return a description of the cancellation and its credit
   */
  public String cancel(String id, int year, int month, int day) {
    var result =
        cancelSubscription.cancel(
            new CancelSubscription.Command(SubscriptionId.of(id), LocalDate.of(year, month, day)));
    return "subscription " + id + " cancelled, net " + result.proration().net();
  }
}
