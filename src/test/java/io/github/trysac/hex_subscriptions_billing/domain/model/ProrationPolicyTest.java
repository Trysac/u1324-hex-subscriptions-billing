package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/**
 * Tests of {@link ProrationPolicy}, one test per documented edge case with its hand computation.
 */
class ProrationPolicyTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
  private static final Plan PRO = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));
  private static final Plan FREE = new Plan(Plan.Code.of("free"), Money.of("0.00", "USD"));

  private final ProrationPolicy policy = new ProrationPolicy();

  /** June 2026: a 30-day period, 2026-06-01 to 2026-06-30. */
  private static BillingPeriod june() {
    return BillingPeriod.monthly(YearMonth.of(2026, 6));
  }

  @Test
  void upgradeOnDay16OfA30DayPeriodCharges10_67() {
    // Hand computation: day 16 of 30 settles 30 - 16 + 2 = 16 days.
    // Credit: 10.00 x 16 / 30 = 5.3333... -> 5.33 (half-even).
    // Charge: 30.00 x 16 / 30 = 16.00 exactly.
    // Net: 16.00 - 5.33 = 10.67, each line rounded on its own.
    Proration proration =
        policy.prorate(PlanChange.between(BASIC, PRO), june(), LocalDate.of(2026, 6, 16));
    assertEquals(Money.of("5.33", "USD"), proration.credit());
    assertEquals(Money.of("16.00", "USD"), proration.charge());
    assertEquals(Money.of("10.67", "USD"), proration.net());
    assertEquals(16, proration.settledDays());
    assertEquals(30, proration.periodDays());
  }

  @Test
  void sameDayCancellationChargesNothing() {
    // Hand computation: a cancellation on day 1 settles the whole 30-day period.
    // Credit: 10.00 x 30 / 30 = 10.00. Charge: the new plan is none, so 0.00.
    Proration proration =
        policy.prorate(new PlanChange.Cancel(BASIC), june(), LocalDate.of(2026, 6, 1));
    assertEquals(Money.of("10.00", "USD"), proration.credit());
    assertEquals(Money.of("0.00", "USD"), proration.charge());
    assertEquals(Money.of("-10.00", "USD"), proration.net());
  }

  @Test
  void lastDayOfTheMonth() {
    // Hand computation: day 30 of 30 settles 30 - 30 + 2 = 2 days.
    // Credit: 10.00 x 2 / 30 = 0.6666... -> 0.67. Charge: 30.00 x 2 / 30 = 2.00.
    Proration proration =
        policy.prorate(PlanChange.between(BASIC, PRO), june(), LocalDate.of(2026, 6, 30));
    assertEquals(Money.of("0.67", "USD"), proration.credit());
    assertEquals(Money.of("2.00", "USD"), proration.charge());
    assertEquals(Money.of("1.33", "USD"), proration.net());
    assertEquals(2, proration.settledDays());
  }

  @Test
  void leapDayOfFebruary2028() {
    // Hand computation: 2028-02-29 is day 29 of a 29-day period, settling 29 - 29 + 2 = 2 days.
    // Credit: 10.00 x 2 / 29 = 0.6896... -> 0.69. Charge: 30.00 x 2 / 29 = 2.0689... -> 2.07.
    BillingPeriod february = BillingPeriod.monthly(YearMonth.of(2028, 2));
    Proration proration =
        policy.prorate(PlanChange.between(BASIC, PRO), february, LocalDate.of(2028, 2, 29));
    assertEquals(Money.of("0.69", "USD"), proration.credit());
    assertEquals(Money.of("2.07", "USD"), proration.charge());
    assertEquals(Money.of("1.38", "USD"), proration.net());
    assertEquals(29, proration.periodDays());
  }

  @Test
  void upgradeFollowedByDowngrade() {
    // Hand computation of the upgrade on day 16: as above, net 10.67.
    Proration upgrade =
        policy.prorate(PlanChange.between(BASIC, PRO), june(), LocalDate.of(2026, 6, 16));
    assertEquals(Money.of("10.67", "USD"), upgrade.net());
    // Hand computation of the downgrade on day 21: settles 30 - 21 + 2 = 11 days.
    // Credit: 30.00 x 11 / 30 = 11.00. Charge: 10.00 x 11 / 30 = 3.6666... -> 3.67.
    // Net: 11.00 - 3.67 = -7.33, a refund.
    Proration downgrade =
        policy.prorate(PlanChange.between(PRO, BASIC), june(), LocalDate.of(2026, 6, 21));
    assertEquals(Money.of("11.00", "USD"), downgrade.credit());
    assertEquals(Money.of("3.67", "USD"), downgrade.charge());
    assertEquals(Money.of("-7.33", "USD"), downgrade.net());
    assertEquals(11, downgrade.settledDays());
  }

  @Test
  void downgradeToAFreePlan() {
    // Hand computation: day 16 of 30 settles 16 days.
    // Credit: 10.00 x 16 / 30 = 5.3333... -> 5.33. Charge: 0.00 x 16 / 30 = 0.00.
    Proration proration =
        policy.prorate(PlanChange.between(BASIC, FREE), june(), LocalDate.of(2026, 6, 16));
    assertEquals(Money.of("5.33", "USD"), proration.credit());
    assertEquals(Money.of("0.00", "USD"), proration.charge());
    assertEquals(Money.of("-5.33", "USD"), proration.net());
  }

  @Test
  void rejectsDatesOutsideThePeriod() {
    InvalidInputException error =
        assertThrows(
            InvalidInputException.class,
            () -> policy.prorate(PlanChange.between(BASIC, PRO), june(), LocalDate.of(2026, 7, 1)));
    assertEquals("date_outside_period", error.code());
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(
        NullPointerException.class, () -> policy.prorate(null, june(), LocalDate.of(2026, 6, 16)));
    assertThrows(
        NullPointerException.class,
        () -> policy.prorate(PlanChange.between(BASIC, PRO), null, LocalDate.of(2026, 6, 16)));
    assertThrows(
        NullPointerException.class,
        () -> policy.prorate(PlanChange.between(BASIC, PRO), june(), null));
  }
}
