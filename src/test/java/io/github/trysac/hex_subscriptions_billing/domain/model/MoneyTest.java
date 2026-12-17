package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.exception.CurrencyMismatchException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests of {@link Money}. */
class MoneyTest {

  private static final Currency USD = Currency.getInstance("USD");
  private static final Currency EUR = Currency.getInstance("EUR");

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"10.005|10.00", "2.345|2.34", "5.335|5.34", "1|1.00"})
  void keepsScaleTwoRoundedHalfEven(String input, String want) {
    Money money = Money.of(input, "USD");
    assertEquals(2, money.amount().scale());
    assertEquals(new BigDecimal(want), money.amount());
  }

  @Test
  void fiveDollarsKeepsScaleTwo() {
    // Acceptance literal: a credit of 5.00 stays 5.00 at scale 2.
    Money five = Money.of("5.00", "USD");
    assertEquals(2, five.amount().scale());
    assertEquals(new BigDecimal("5.00"), five.amount());
    assertEquals("5.00 USD", five.toString());
  }

  @Test
  void roundingModeIsHalfEven() {
    // Acceptance literal: every line is rounded HALF_EVEN.
    assertEquals("HALF_EVEN", Money.ROUNDING.name());
    assertEquals(RoundingMode.HALF_EVEN, Money.ROUNDING);
  }

  @Test
  void parsesCurrencyAndAmount() {
    Money money = Money.of(" 12.5 ", "USD");
    assertEquals(USD, money.currency());
    assertEquals(new BigDecimal("12.50"), money.amount());
  }

  @Test
  void zeroOfACurrency() {
    assertTrue(Money.zero(EUR).isZero());
    assertEquals(EUR, Money.zero(EUR).currency());
  }

  @Test
  void addsAndSubtractsSameCurrency() {
    Money ten = Money.of("10.00", "USD");
    Money four = Money.of("4.25", "USD");
    assertEquals(Money.of("14.25", "USD"), ten.plus(four));
    assertEquals(Money.of("5.75", "USD"), ten.minus(four));
  }

  @Test
  void rejectsMixingCurrencies() {
    Money usd = Money.of("1.00", "USD");
    Money eur = Money.of("1.00", "EUR");
    CurrencyMismatchException error =
        assertThrows(CurrencyMismatchException.class, () -> usd.plus(eur));
    assertEquals("currency_mismatch", error.code());
    assertEquals(USD, error.left());
    assertEquals(EUR, error.right());
    assertThrows(CurrencyMismatchException.class, () -> usd.minus(eur));
    assertThrows(CurrencyMismatchException.class, () -> usd.compareTo(eur));
  }

  @Test
  void negatesMultipliesAndCompares() {
    Money ten = Money.of("10.00", "USD");
    assertEquals(Money.of("-10.00", "USD"), ten.negated());
    assertEquals(Money.of("3.33", "USD"), ten.times(new BigDecimal("0.333")));
    assertTrue(ten.compareTo(Money.of("4.00", "USD")) > 0);
    assertTrue(ten.isNegative() == false);
    assertTrue(Money.of("-1.00", "USD").isNegative());
  }

  @Test
  void proratesRoundingHalfEvenPerLine() {
    // Hand computation: 10.00 x 16 / 30 = 5.3333... -> 5.33 (half-even).
    Money ten = Money.of("10.00", "USD");
    assertEquals(Money.of("5.33", "USD"), ten.prorated(16, 30));
    // Hand computation: 30.00 x 16 / 30 = 16.00 exactly.
    assertEquals(Money.of("16.00", "USD"), Money.of("30.00", "USD").prorated(16, 30));
    assertEquals(Money.of("0.00", "USD"), ten.prorated(0, 30));
    assertEquals(ten, ten.prorated(30, 30));
  }

  @Test
  void rejectsBadProrationCounts() {
    Money ten = Money.of("10.00", "USD");
    assertThrows(InvalidInputException.class, () -> ten.prorated(1, 0));
    assertThrows(InvalidInputException.class, () -> ten.prorated(-1, 30));
    assertThrows(InvalidInputException.class, () -> ten.prorated(31, 30));
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "", "1,5", "  "})
  void rejectsMalformedAmounts(String amount) {
    assertThrows(InvalidInputException.class, () -> Money.of(amount, "USD"));
  }

  @Test
  void rejectsMalformedCurrency() {
    assertThrows(InvalidInputException.class, () -> Money.of("1.00", "XX"));
  }

  @Test
  void rejectsTooLongText() {
    assertThrows(
        InvalidInputException.class, () -> Money.of("1".repeat(Money.MAX_TEXT_LENGTH + 1), "USD"));
    assertThrows(
        InvalidInputException.class, () -> Money.of("1.00", "u".repeat(Money.MAX_TEXT_LENGTH + 1)));
  }

  @Test
  void rejectsAmountsOutOfRange() {
    assertThrows(InvalidInputException.class, () -> Money.of("1000000000.01", "USD"));
    assertThrows(InvalidInputException.class, () -> Money.of("-1000000000.01", "USD"));
  }

  @Test
  void rejectsHugeExponentsBeforeExpandingThem() {
    // A huge negative scale would make setScale expand to ~10^1000000001 digits.
    assertThrows(InvalidInputException.class, () -> Money.of("1E999999999", "USD"));
    assertThrows(
        InvalidInputException.class,
        () -> new Money(new BigDecimal("1E999999999"), Currency.getInstance("USD")));
  }

  @Test
  void rendersAsPlainText() {
    assertEquals("10.00 USD", Money.of("10.00", "USD").toString());
    assertEquals(
        "10.00 " + Currency.getInstance(Locale.US).getCurrencyCode(),
        Money.of("10.00", "USD").toString());
  }

  @Test
  void rejectsNullOperands() {
    Money ten = Money.of("10.00", "USD");
    assertThrows(NullPointerException.class, () -> ten.plus(null));
    assertThrows(NullPointerException.class, () -> ten.minus(null));
    assertThrows(NullPointerException.class, () -> ten.times(null));
    assertThrows(NullPointerException.class, () -> ten.compareTo(null));
    assertThrows(NullPointerException.class, () -> Money.of(null, "USD"));
    assertThrows(NullPointerException.class, () -> Money.of("1.00", null));
    assertThrows(NullPointerException.class, () -> Money.zero(null));
    assertThrows(NullPointerException.class, () -> new Money(null, USD));
    assertThrows(NullPointerException.class, () -> new Money(BigDecimal.ONE, null));
  }
}
