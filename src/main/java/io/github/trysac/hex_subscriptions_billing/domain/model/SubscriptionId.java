package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.util.Objects;

/**
 * The stable identity of a subscription.
 *
 * @param value the identifier text, one to {@value #MAX_LENGTH} characters, not blank
 */
public record SubscriptionId(String value) {

  /** Longest identifier accepted. */
  public static final int MAX_LENGTH = 64;

  /**
   * Creates the identifier.
   *
   * @param value the identifier text
   * @throws InvalidInputException when the text is blank or longer than {@value #MAX_LENGTH}
   */
  public SubscriptionId {
    Objects.requireNonNull(value, "value");
    String trimmed = value.strip();
    if (trimmed.isEmpty()) {
      throw InvalidInputException.outOfRange(
          "invalid_subscription_id", "subscription id", "not blank");
    }
    if (trimmed.length() > MAX_LENGTH) {
      throw InvalidInputException.outOfRange(
          "invalid_subscription_id", "subscription id", "at most " + MAX_LENGTH + " characters");
    }
    value = trimmed;
  }

  /**
   * Creates the identifier from text.
   *
   * @param value the identifier text
   * @return the identifier
   */
  public static SubscriptionId of(String value) {
    return new SubscriptionId(value);
  }

  @Override
  public String toString() {
    return value;
  }
}
