package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.domain.exception.CurrencyMismatchException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

/** Tests of {@link Proration}. */
class ProrationTest {

  private static Money usd(String amount) {
    return Money.of(amount, "USD");
  }

  @Test
  void netIsChargeMinusCredit() {
    // Hand computation of the acceptance case: credit 5.33, charge 16.00, net 10.67.
    Proration proration = new Proration(usd("5.33"), usd("16.00"), 16, 30);
    assertEquals(usd("10.67"), proration.net());
    assertEquals(16, proration.settledDays());
    assertEquals(30, proration.periodDays());
  }

  @Test
  void netCanBeNegative() {
    Proration refund = new Proration(usd("16.00"), usd("5.33"), 16, 30);
    assertEquals(usd("-10.67"), refund.net());
  }

  @Test
  void rejectsMixedCurrencies() {
    assertThrows(
        CurrencyMismatchException.class,
        () -> new Proration(usd("1.00"), Money.of("1.00", "EUR"), 1, 30));
  }

  @Test
  void rejectsNegativeLines() {
    assertThrows(
        InvalidInputException.class, () -> new Proration(usd("-0.01"), usd("1.00"), 1, 30));
    assertThrows(
        InvalidInputException.class, () -> new Proration(usd("1.00"), usd("-0.01"), 1, 30));
  }

  @Test
  void rejectsBadDayCounts() {
    assertThrows(InvalidInputException.class, () -> new Proration(usd("1.00"), usd("1.00"), 1, 0));
    assertThrows(
        InvalidInputException.class, () -> new Proration(usd("1.00"), usd("1.00"), -1, 30));
    assertThrows(
        InvalidInputException.class, () -> new Proration(usd("1.00"), usd("1.00"), 31, 30));
  }

  @Test
  void rejectsNullLines() {
    assertThrows(NullPointerException.class, () -> new Proration(null, usd("1.00"), 1, 30));
    assertThrows(NullPointerException.class, () -> new Proration(usd("1.00"), null, 1, 30));
  }
}
