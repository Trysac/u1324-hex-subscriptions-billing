package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.CurrencyMismatchException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.util.Objects;

/**
 * The two lines of a proration and the days they settle.
 *
 * <p>The credit refunds the old plan, the charge bills the new one, and {@link #net()} is exactly
 * {@code charge - credit}: every line is rounded half-even on its own before the subtraction.
 *
 * @param credit the amount refunded on the old plan, never negative
 * @param charge the amount billed on the new plan, never negative
 * @param settledDays the number of days the change settles
 * @param periodDays the length of the period the change falls in
 */
public record Proration(Money credit, Money charge, int settledDays, int periodDays) {

  /**
   * Creates a proration.
   *
   * @param credit the amount refunded on the old plan, never negative
   * @param charge the amount billed on the new plan, never negative
   * @param settledDays the number of days the change settles
   * @param periodDays the length of the period the change falls in
   * @throws CurrencyMismatchException when the two lines use different currencies
   * @throws InvalidInputException when a line is negative or a day count is out of range
   */
  public Proration {
    Objects.requireNonNull(credit, "credit");
    Objects.requireNonNull(charge, "charge");
    if (!credit.currency().equals(charge.currency())) {
      throw new CurrencyMismatchException(credit.currency(), charge.currency());
    }
    if (credit.isNegative() || charge.isNegative()) {
      throw InvalidInputException.outOfRange("invalid_proration", "each line", "zero or positive");
    }
    if (periodDays <= 0 || settledDays < 0 || settledDays > periodDays) {
      throw InvalidInputException.outOfRange(
          "invalid_proration", "settled days", "between 0 and " + periodDays);
    }
  }

  /**
   * Returns the amount the customer owes for the change: the charge minus the credit.
   *
   * @return the net amount, negative when the change refunds money
   */
  public Money net() {
    return charge.minus(credit);
  }
}
