package io.github.trysac.hex_subscriptions_billing.domain.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Currency;
import org.junit.jupiter.api.Test;

/** Tests of the exception hierarchy of the domain. */
class ExceptionsTest {

  @Test
  void baseExceptionCarriesCodeAndMessage() {
    SubscriptionsBillingException error = new SubscriptionsBillingException("a_code", "a message");
    assertEquals("a_code", error.code());
    assertEquals("a message", error.getMessage());
  }

  @Test
  void malformedEchoesAtMostTwoHundredCharacters() {
    String longInput = "x".repeat(SubscriptionsBillingException.MAX_ECHOED_INPUT + 10);
    InvalidInputException error = InvalidInputException.malformed("bad", "value", longInput);
    assertEquals("bad", error.code());
    String message = error.getMessage();
    String echoed = message.substring(message.indexOf('\'') + 1, message.lastIndexOf('\''));
    assertEquals(SubscriptionsBillingException.MAX_ECHOED_INPUT + 3, echoed.length());
    InvalidInputException shortError = InvalidInputException.malformed("bad", "value", "abc");
    assertEquals("value 'abc' is not valid", shortError.getMessage());
  }

  @Test
  void malformedHandlesNullInput() {
    InvalidInputException error = InvalidInputException.malformed("bad", "value", null);
    assertEquals("value 'null' is not valid", error.getMessage());
  }

  @Test
  void outOfRangeNamesTheRule() {
    InvalidInputException error = InvalidInputException.outOfRange("bad", "days", "positive");
    assertEquals("bad", error.code());
    assertEquals("days must be positive", error.getMessage());
  }

  @Test
  void plainConstructorKeepsCodeAndMessage() {
    InvalidInputException direct = new InvalidInputException("c", "m");
    assertEquals("c", direct.code());
    SubscriptionStateException state = new SubscriptionStateException("s", "m");
    assertEquals("s", state.code());
    assertEquals("m", state.getMessage());
  }

  @Test
  void currencyMismatchExposesBothCurrencies() {
    CurrencyMismatchException error =
        new CurrencyMismatchException(Currency.getInstance("USD"), Currency.getInstance("EUR"));
    assertEquals(CurrencyMismatchException.CODE, error.code());
    assertEquals("USD", error.left().getCurrencyCode());
    assertEquals("EUR", error.right().getCurrencyCode());
    assertEquals("cannot combine USD with EUR", error.getMessage());
  }

  @Test
  void currencyMismatchRejectsNullCurrencies() {
    assertThrows(
        NullPointerException.class,
        () -> new CurrencyMismatchException(null, Currency.getInstance("USD")));
    assertThrows(
        NullPointerException.class,
        () -> new CurrencyMismatchException(Currency.getInstance("USD"), null));
  }

  @Test
  void baseExceptionRejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> new SubscriptionsBillingException(null, "m"));
    assertThrows(NullPointerException.class, () -> new SubscriptionsBillingException("c", null));
  }

  @Test
  void truncateKeepsShortInputIntact() {
    assertNull(SubscriptionsBillingException.truncate(null));
    assertEquals("abc", SubscriptionsBillingException.truncate("abc"));
  }
}
