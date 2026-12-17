package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A plan a customer can subscribe to: a stable code and a monthly price.
 *
 * @param code the stable code of the plan
 * @param monthlyPrice the price of one month of the plan, never negative
 */
public record Plan(Code code, Money monthlyPrice) {

  /**
   * Creates a plan.
   *
   * @param code the stable code of the plan
   * @param monthlyPrice the price of one month, never negative
   * @throws InvalidInputException when the price is negative
   */
  public Plan {
    Objects.requireNonNull(code, "code");
    Objects.requireNonNull(monthlyPrice, "monthlyPrice");
    if (monthlyPrice.isNegative()) {
      throw InvalidInputException.outOfRange(
          "invalid_plan", "price of plan " + code.value(), "zero or positive");
    }
  }

  /**
   * The stable code of a plan.
   *
   * @param value one to {@value #MAX_LENGTH} letters, digits, hyphens or underscores
   */
  public record Code(String value) {

    /** Longest code accepted. */
    public static final int MAX_LENGTH = 32;

    private static final Pattern SHAPE = Pattern.compile("[A-Za-z0-9_-]{1," + MAX_LENGTH + "}");

    /**
     * Creates a code.
     *
     * @param value the code text
     * @throws InvalidInputException when the text is blank, too long or has other characters
     */
    public Code {
      Objects.requireNonNull(value, "value");
      String trimmed = value.strip();
      if (trimmed.isEmpty()) {
        throw InvalidInputException.outOfRange("invalid_plan_code", "plan code", "not blank");
      }
      if (trimmed.length() > MAX_LENGTH) {
        throw InvalidInputException.outOfRange(
            "invalid_plan_code", "plan code", "at most " + MAX_LENGTH + " characters");
      }
      if (!SHAPE.matcher(trimmed).matches()) {
        throw InvalidInputException.malformed("invalid_plan_code", "plan code", trimmed);
      }
      value = trimmed;
    }

    /**
     * Creates a code from text.
     *
     * @param value the code text
     * @return the code
     */
    public static Code of(String value) {
      return new Code(value);
    }

    @Override
    public String toString() {
      return value;
    }
  }
}
