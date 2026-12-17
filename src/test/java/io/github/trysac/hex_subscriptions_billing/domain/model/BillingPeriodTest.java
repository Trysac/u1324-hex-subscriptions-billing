package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Tests of {@link BillingPeriod}. */
class BillingPeriodTest {

  private static final BillingPeriod JUNE =
      BillingPeriod.monthly(YearMonth.of(2026, 6)); // 2026-06-01, 30 days.

  @Test
  void monthlyPeriodCoversTheWholeMonth() {
    assertEquals(LocalDate.of(2026, 6, 1), JUNE.start());
    assertEquals(30, JUNE.days());
    assertEquals(LocalDate.of(2026, 6, 30), JUNE.endInclusive());
    assertEquals(LocalDate.of(2026, 7, 1), JUNE.endExclusive());
  }

  @Test
  void februaryOfALeapYearHas29Days() {
    BillingPeriod february = BillingPeriod.monthly(YearMonth.of(2028, 2));
    assertEquals(29, february.days());
    assertEquals(LocalDate.of(2028, 2, 29), february.endInclusive());
    assertTrue(february.contains(LocalDate.of(2028, 2, 29)));
    assertFalse(february.contains(LocalDate.of(2028, 3, 1)));
  }

  @Test
  void containsCoversStartAndLastDayOnly() {
    assertTrue(JUNE.contains(LocalDate.of(2026, 6, 1)));
    assertTrue(JUNE.contains(LocalDate.of(2026, 6, 30)));
    assertFalse(JUNE.contains(LocalDate.of(2026, 5, 31)));
    assertFalse(JUNE.contains(LocalDate.of(2026, 7, 1)));
  }

  @Test
  void dayOfPeriodIsOneBased() {
    assertEquals(1, JUNE.dayOfPeriod(LocalDate.of(2026, 6, 1)));
    assertEquals(16, JUNE.dayOfPeriod(LocalDate.of(2026, 6, 16)));
    assertEquals(30, JUNE.dayOfPeriod(LocalDate.of(2026, 6, 30)));
  }

  @Test
  void daysRemainingExcludesTheDayItself() {
    assertEquals(14, JUNE.daysRemaining(LocalDate.of(2026, 6, 16)));
    assertEquals(29, JUNE.daysRemaining(LocalDate.of(2026, 6, 1)));
    assertEquals(0, JUNE.daysRemaining(LocalDate.of(2026, 6, 30)));
  }

  @Test
  void settledDaysCountsTheChangeDayTwice() {
    // Hand computation: day 16 of 30 settles 30 - 16 + 2 = 16 days.
    assertEquals(16, JUNE.settledDays(LocalDate.of(2026, 6, 16)));
    // Day 1 would settle 31 days, capped at the length of the period.
    assertEquals(30, JUNE.settledDays(LocalDate.of(2026, 6, 1)));
    // The last day settles only itself, twice.
    assertEquals(2, JUNE.settledDays(LocalDate.of(2026, 6, 30)));
  }

  @Test
  void rejectsLengthsOutsideOneToMaxDays() {
    assertThrows(InvalidInputException.class, () -> new BillingPeriod(LocalDate.of(2026, 6, 1), 0));
    assertThrows(
        InvalidInputException.class,
        () -> new BillingPeriod(LocalDate.of(2026, 6, 1), BillingPeriod.MAX_DAYS + 1));
    assertEquals(1, new BillingPeriod(LocalDate.of(2026, 6, 1), 1).days());
  }

  @Test
  void rejectsDatesOutsideThePeriod() {
    assertThrows(InvalidInputException.class, () -> JUNE.dayOfPeriod(LocalDate.of(2026, 5, 31)));
    assertThrows(InvalidInputException.class, () -> JUNE.daysRemaining(LocalDate.of(2026, 7, 1)));
    assertThrows(InvalidInputException.class, () -> JUNE.settledDays(LocalDate.of(2026, 7, 1)));
  }

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> new BillingPeriod(null, 30));
    assertThrows(NullPointerException.class, () -> BillingPeriod.monthly(null));
    assertThrows(NullPointerException.class, () -> JUNE.contains(null));
    assertThrows(NullPointerException.class, () -> JUNE.dayOfPeriod(null));
  }
}
