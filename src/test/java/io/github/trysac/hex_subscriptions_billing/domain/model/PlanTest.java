package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests of {@link Plan} and {@link Plan.Code}. */
class PlanTest {

  private static Money price(String amount) {
    return Money.of(amount, "USD");
  }

  @Test
  void holdsCodeAndPrice() {
    Plan plan = new Plan(Plan.Code.of("pro-30"), price("30.00"));
    assertEquals("pro-30", plan.code().value());
    assertEquals(price("30.00"), plan.monthlyPrice());
    assertEquals("pro-30", plan.code().toString());
  }

  @Test
  void codeIsTrimmed() {
    assertEquals("basic", Plan.Code.of("  basic \n").value());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   ", "a b", "café", "a#1"})
  void rejectsBadCodes(String value) {
    assertThrows(InvalidInputException.class, () -> Plan.Code.of(value));
  }

  @Test
  void rejectsTooLongCodes() {
    assertThrows(
        InvalidInputException.class, () -> Plan.Code.of("a".repeat(Plan.Code.MAX_LENGTH + 1)));
  }

  @Test
  void rejectsNegativePriceButAcceptsFreePlan() {
    assertThrows(InvalidInputException.class, () -> new Plan(Plan.Code.of("bad"), price("-0.01")));
    assertEquals(price("0.00"), new Plan(Plan.Code.of("free"), price("0.00")).monthlyPrice());
  }

  @Test
  void rejectsNullParts() {
    assertThrows(NullPointerException.class, () -> new Plan(null, price("1.00")));
    assertThrows(NullPointerException.class, () -> new Plan(Plan.Code.of("x"), null));
    assertThrows(NullPointerException.class, () -> Plan.Code.of(null));
  }
}
