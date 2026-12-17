package io.github.trysac.hex_subscriptions_billing.domain.exception;

import java.io.Serial;
import java.util.Currency;
import java.util.Objects;

/**
 * Raised when an operation mixes two different currencies.
 *
 * <p>Adding {@code USD} to {@code EUR} is never coerced: it fails with this error and the
 * machine-readable code {@value #CODE}.
 */
public final class CurrencyMismatchException extends SubscriptionsBillingException {

  /** Stable machine-readable code of this error. */
  public static final String CODE = "currency_mismatch";

  @Serial private static final long serialVersionUID = 1L;

  private final Currency left;
  private final Currency right;

  /**
   * Creates the error for two currencies that cannot be combined.
   *
   * @param left the currency of the left operand
   * @param right the currency of the right operand
   */
  public CurrencyMismatchException(Currency left, Currency right) {
    super(
        CODE,
        "cannot combine "
            + Objects.requireNonNull(left, "left").getCurrencyCode()
            + " with "
            + Objects.requireNonNull(right, "right").getCurrencyCode());
    this.left = left;
    this.right = right;
  }

  /**
   * Returns the currency of the left operand.
   *
   * @return the left currency
   */
  public Currency left() {
    return left;
  }

  /**
   * Returns the currency of the right operand.
   *
   * @return the right currency
   */
  public Currency right() {
    return right;
  }
}
