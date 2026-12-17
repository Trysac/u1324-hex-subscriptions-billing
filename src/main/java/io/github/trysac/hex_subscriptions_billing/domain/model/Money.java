package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.CurrencyMismatchException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * An amount of money in one currency, always kept at scale 2 and rounded half-even.
 *
 * <p>Instances are immutable. Every operation that can change the scale rounds with {@link
 * RoundingMode#HALF_EVEN}, the rounding this library specifies, so that two amounts are equal
 * exactly when they hold the same currency and the same two decimals. Amounts of different
 * currencies are never combined silently: see {@link CurrencyMismatchException}.
 *
 * @param amount the amount, rounded to scale 2 on construction
 * @param currency the currency of the amount
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

  /** Number of decimals every amount carries. */
  public static final int SCALE = 2;

  /** Rounding applied whenever an amount is reduced to {@link #SCALE} decimals. */
  public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

  /** Largest absolute amount accepted, so that in-memory accumulations stay bounded. */
  public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000.00");

  /** Longest text accepted by {@link #of(String, String)}. */
  public static final int MAX_TEXT_LENGTH = 64;

  /** Most integer digits accepted, so that {@code setScale} stays cheap. */
  private static final int MAX_INTEGER_DIGITS = 13;

  /**
   * Creates an amount, rounding it to scale 2 with {@link #ROUNDING}.
   *
   * @param amount the amount, rounded to scale 2
   * @param currency the currency of the amount
   * @throws InvalidInputException when the rounded amount is larger than {@link #MAX_AMOUNT}
   */
  public Money {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currency, "currency");
    // Guard before setScale: a huge negative scale (as in "1E999999999") would make setScale try
    // to expand the number to about 10^1000000001 digits.
    if (amount.precision() - amount.scale() > MAX_INTEGER_DIGITS) {
      throw InvalidInputException.outOfRange(
          "amount_out_of_range", "amount", "at most " + MAX_INTEGER_DIGITS + " integer digits");
    }
    BigDecimal normalized = amount.setScale(SCALE, ROUNDING);
    if (normalized.abs().compareTo(MAX_AMOUNT) > 0) {
      throw InvalidInputException.outOfRange(
          "amount_out_of_range", "amount", "at most " + MAX_AMOUNT.toPlainString());
    }
    amount = normalized;
  }

  /**
   * Parses money from text.
   *
   * @param amount the decimal amount, at most {@value #MAX_TEXT_LENGTH} characters
   * @param currencyCode the ISO 4217 alphabetic code, for example {@code USD}
   * @return the parsed amount, at scale 2
   * @throws InvalidInputException when the amount or the currency code is malformed
   */
  public static Money of(String amount, String currencyCode) {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currencyCode, "currencyCode");
    if (amount.length() > MAX_TEXT_LENGTH) {
      throw InvalidInputException.outOfRange(
          "invalid_money", "amount", "at most " + MAX_TEXT_LENGTH + " characters");
    }
    if (currencyCode.length() > MAX_TEXT_LENGTH) {
      throw InvalidInputException.outOfRange(
          "invalid_money", "currency", "at most " + MAX_TEXT_LENGTH + " characters");
    }
    BigDecimal parsed;
    try {
      parsed = new BigDecimal(amount.strip());
    } catch (NumberFormatException unused) {
      throw InvalidInputException.malformed("invalid_money", "amount", amount);
    }
    Currency parsedCurrency;
    try {
      parsedCurrency = Currency.getInstance(currencyCode.strip());
    } catch (IllegalArgumentException unused) {
      throw InvalidInputException.malformed("invalid_money", "currency", currencyCode);
    }
    return new Money(parsed, parsedCurrency);
  }

  /**
   * Returns zero in a currency.
   *
   * @param currency the currency of the zero amount
   * @return zero in {@code currency}
   */
  public static Money zero(Currency currency) {
    return new Money(BigDecimal.ZERO, currency);
  }

  /**
   * Adds another amount of the same currency.
   *
   * @param other the amount to add
   * @return the sum
   * @throws CurrencyMismatchException when {@code other} uses another currency
   */
  public Money plus(Money other) {
    Objects.requireNonNull(other, "other");
    requireSameCurrency(other);
    return new Money(amount.add(other.amount), currency);
  }

  /**
   * Subtracts another amount of the same currency.
   *
   * @param other the amount to subtract
   * @return the difference
   * @throws CurrencyMismatchException when {@code other} uses another currency
   */
  public Money minus(Money other) {
    Objects.requireNonNull(other, "other");
    requireSameCurrency(other);
    return new Money(amount.subtract(other.amount), currency);
  }

  /**
   * Returns the opposite amount.
   *
   * @return the negated amount
   */
  public Money negated() {
    return new Money(amount.negate(), currency);
  }

  /**
   * Multiplies the amount, rounding the product to scale 2 half-even.
   *
   * @param factor the multiplier
   * @return the rounded product
   */
  public Money times(BigDecimal factor) {
    Objects.requireNonNull(factor, "factor");
    return new Money(amount.multiply(factor), currency);
  }

  /**
   * Prorates the amount over part of a period, rounding half-even per line.
   *
   * <p>The multiplication happens exactly before the division, so the only rounding applied is the
   * one of the constructor.
   *
   * @param days the number of days to settle, between 0 and {@code periodDays}
   * @param periodDays the length of the period in days, positive
   * @return the prorated amount
   * @throws InvalidInputException when a day count is out of range
   */
  public Money prorated(int days, int periodDays) {
    if (periodDays <= 0) {
      throw InvalidInputException.outOfRange("invalid_proration", "period days", "positive");
    }
    if (days < 0 || days > periodDays) {
      throw InvalidInputException.outOfRange(
          "invalid_proration", "days", "between 0 and " + periodDays);
    }
    BigDecimal exact = amount.multiply(BigDecimal.valueOf(days));
    return new Money(exact.divide(BigDecimal.valueOf(periodDays), SCALE, ROUNDING), currency);
  }

  /**
   * Tells whether the amount is zero.
   *
   * @return {@code true} when the amount is zero
   */
  public boolean isZero() {
    return amount.signum() == 0;
  }

  /**
   * Tells whether the amount is below zero.
   *
   * @return {@code true} when the amount is negative
   */
  public boolean isNegative() {
    return amount.signum() < 0;
  }

  @Override
  public int compareTo(Money other) {
    Objects.requireNonNull(other, "other");
    requireSameCurrency(other);
    return amount.compareTo(other.amount);
  }

  @Override
  public String toString() {
    return amount.toPlainString() + " " + currency.getCurrencyCode();
  }

  private void requireSameCurrency(Money other) {
    if (!currency.equals(other.currency)) {
      throw new CurrencyMismatchException(currency, other.currency);
    }
  }
}
