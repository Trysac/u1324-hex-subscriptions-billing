package io.github.trysac.hex_subscriptions_billing.domain.exception;

import java.io.Serial;
import java.util.Objects;

/**
 * Base class of every error raised by this library.
 *
 * <p>Each error carries a stable, machine-readable {@linkplain #code() code} so that callers branch
 * on the code instead of parsing messages. Messages never echo more than {@value #MAX_ECHOED_INPUT}
 * characters of the offending input.
 */
public class SubscriptionsBillingException extends RuntimeException {

  /** Longest fragment of untrusted input a message may echo. */
  public static final int MAX_ECHOED_INPUT = 200;

  @Serial private static final long serialVersionUID = 1L;

  private final String code;

  /**
   * Creates an error.
   *
   * @param code the stable machine-readable code
   * @param message the human-readable message
   */
  public SubscriptionsBillingException(String code, String message) {
    super(Objects.requireNonNull(message, "message"));
    this.code = Objects.requireNonNull(code, "code");
  }

  /**
   * Returns the stable machine-readable code of this error.
   *
   * @return the code, for example {@code currency_mismatch}
   */
  public String code() {
    return code;
  }

  /**
   * Truncates untrusted input so that a message can echo it safely.
   *
   * @param input the untrusted input, may be {@code null}
   * @return the input cut to {@value #MAX_ECHOED_INPUT} characters, or {@code null}
   */
  protected static String truncate(String input) {
    if (input == null || input.length() <= MAX_ECHOED_INPUT) {
      return input;
    }
    return input.substring(0, MAX_ECHOED_INPUT) + "...";
  }
}
