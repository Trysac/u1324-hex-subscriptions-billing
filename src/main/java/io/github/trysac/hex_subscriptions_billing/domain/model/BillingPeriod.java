package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * A billing period: a first day and a length in days.
 *
 * <p>Days of a period are numbered 1 to {@link #days()}, the first day included and the last day
 * included. A plan change on day {@code d} of an {@code n}-day period settles {@link
 * #settledDays(LocalDate)} days: the change day, the days that follow it, and the change day once
 * more, because the customer is credited the change day on the old plan and charged for it on the
 * new one. Day 16 of a 30-day period therefore settles 16 days.
 *
 * @param start the first day of the period
 * @param days the length of the period in days, 1 to {@value #MAX_DAYS}
 */
public record BillingPeriod(LocalDate start, int days) {

  /** Longest period accepted. */
  public static final int MAX_DAYS = 366;

  /**
   * Creates a period.
   *
   * @param start the first day of the period
   * @param days the length of the period in days
   * @throws InvalidInputException when the length is outside 1 to {@value #MAX_DAYS}
   */
  public BillingPeriod {
    Objects.requireNonNull(start, "start");
    if (days < 1 || days > MAX_DAYS) {
      throw InvalidInputException.outOfRange(
          "invalid_period", "period length", "between 1 and " + MAX_DAYS + " days");
    }
  }

  /**
   * Returns the period of a calendar month, from its first day to its last one.
   *
   * @param month the calendar month
   * @return the period covering that month
   */
  public static BillingPeriod monthly(YearMonth month) {
    Objects.requireNonNull(month, "month");
    return new BillingPeriod(month.atDay(1), month.lengthOfMonth());
  }

  /**
   * Returns the last day of the period.
   *
   * @return the last day, included in the period
   */
  public LocalDate endInclusive() {
    return start.plusDays(days - 1L);
  }

  /**
   * Returns the day the next period starts.
   *
   * @return the day after the last day of the period
   */
  public LocalDate endExclusive() {
    return start.plusDays(days);
  }

  /**
   * Tells whether a day falls inside the period.
   *
   * @param date the day to test
   * @return {@code true} when {@code date} is a day of the period
   */
  public boolean contains(LocalDate date) {
    Objects.requireNonNull(date, "date");
    return !date.isBefore(start) && date.isBefore(endExclusive());
  }

  /**
   * Returns the one-based number of a day inside the period.
   *
   * @param date the day, inside the period
   * @return the day number, between 1 and {@link #days()}
   * @throws InvalidInputException when {@code date} is outside the period
   */
  public int dayOfPeriod(LocalDate date) {
    requireWithin(date);
    return (int) (ChronoUnit.DAYS.between(start, date) + 1L);
  }

  /**
   * Returns the number of days left after a day, that day excluded.
   *
   * @param date the day, inside the period
   * @return the number of days after {@code date}, between 0 and {@code days - 1}
   * @throws InvalidInputException when {@code date} is outside the period
   */
  public int daysRemaining(LocalDate date) {
    return days - dayOfPeriod(date);
  }

  /**
   * Returns the number of days a plan change on a day settles.
   *
   * <p>The change day, the days that follow it and the change day again are settled, so a change on
   * day {@code d} of an {@code n}-day period settles {@code n - d + 2} days, capped at {@code n}.
   *
   * @param date the day of the change, inside the period
   * @return the number of settled days, between 1 and {@link #days()}
   * @throws InvalidInputException when {@code date} is outside the period
   */
  public int settledDays(LocalDate date) {
    return Math.min(days, daysRemaining(date) + 2);
  }

  private void requireWithin(LocalDate date) {
    Objects.requireNonNull(date, "date");
    if (!contains(date)) {
      throw new InvalidInputException(
          "date_outside_period", "date " + date + " is outside " + start + " to " + endInclusive());
    }
  }
}
