package io.github.trysac.hex_subscriptions_billing.domain.exception;

import java.io.Serial;

/**
 * Raised when a value handed to the domain is blank, malformed, too long or out of range.
 *
 * <p>The {@linkplain #code() code} names the rule that failed, for example {@code invalid_money} or
 * {@code date_outside_period}.
 */
public final class InvalidInputException extends SubscriptionsBillingException {

  @Serial private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param code the stable machine-readable code
   * @param message the human-readable message
   */
  public InvalidInputException(String code, String message) {
    super(code, message);
  }

  /**
   * Creates the error for text that does not match its expected shape.
   *
   * <p>The offending text is echoed only through {@link #truncate(String)}, so a message never
   * carries more than {@value #MAX_ECHOED_INPUT} characters of input.
   *
   * @param code the stable machine-readable code
   * @param what the name of the offending value, for example {@code plan code}
   * @param input the rejected input
   * @return the error
   */
  public static InvalidInputException malformed(String code, String what, String input) {
    return new InvalidInputException(code, what + " '" + truncate(input) + "' is not valid");
  }

  /**
   * Creates the error for a value outside its allowed range.
   *
   * @param code the stable machine-readable code
   * @param what the name of the offending value
   * @param expected the allowed range, in words
   * @return the error
   */
  public static InvalidInputException outOfRange(String code, String what, String expected) {
    return new InvalidInputException(code, what + " must be " + expected);
  }
}
