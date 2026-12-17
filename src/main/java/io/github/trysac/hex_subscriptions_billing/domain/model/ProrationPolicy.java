package io.github.trysac.hex_subscriptions_billing.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Prices a plan change: the credit for the old plan, the charge for the new plan and their net.
 *
 * <p>Both lines settle the same number of days, taken from {@link BillingPeriod#settledDays}, and
 * each line is rounded half-even on its own after an exact multiplication, so the rounding of one
 * line never leaks into the other.
 */
public final class ProrationPolicy {

  /** Creates the policy. */
  public ProrationPolicy() {}

  /**
   * Prices a change.
   *
   * @param change the change to price
   * @param period the billing period the change falls in
   * @param effectiveDate the day the change takes effect, inside the period
   * @return the credit, the charge and the settled days
   * @throws io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException when
   *     the date is outside the period
   */
  public Proration prorate(PlanChange change, BillingPeriod period, LocalDate effectiveDate) {
    Objects.requireNonNull(change, "change");
    Objects.requireNonNull(period, "period");
    Objects.requireNonNull(effectiveDate, "effectiveDate");
    int periodDays = period.days();
    int settledDays = period.settledDays(effectiveDate);
    return switch (change) {
      case PlanChange.Upgrade upgrade ->
          lines(upgrade.from(), upgrade.to(), settledDays, periodDays);
      case PlanChange.Downgrade downgrade ->
          lines(downgrade.from(), downgrade.to(), settledDays, periodDays);
      case PlanChange.Cancel cancel ->
          new Proration(
              cancel.from().monthlyPrice().prorated(settledDays, periodDays),
              Money.zero(cancel.from().monthlyPrice().currency()),
              settledDays,
              periodDays);
    };
  }

  private static Proration lines(Plan from, Plan to, int settledDays, int periodDays) {
    Money credit = from.monthlyPrice().prorated(settledDays, periodDays);
    Money charge = to.monthlyPrice().prorated(settledDays, periodDays);
    return new Proration(credit, charge, settledDays, periodDays);
  }
}
