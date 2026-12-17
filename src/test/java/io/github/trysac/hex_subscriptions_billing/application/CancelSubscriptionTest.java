package io.github.trysac.hex_subscriptions_billing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.SubscriptionStateException;
import io.github.trysac.hex_subscriptions_billing.domain.model.BillingPeriod;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.ProrationPolicy;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Tests of the {@link CancelSubscription} use case with hand-written fakes of the ports. */
class CancelSubscriptionTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));

  private final Fakes.FakeRepository repository = new Fakes.FakeRepository();
  private final Fakes.FakePublisher publisher = new Fakes.FakePublisher();

  private final CancelSubscription cancelSubscription =
      new CancelSubscription(repository, publisher, new ProrationPolicy());

  private Subscription subscribed() {
    Subscription subscription =
        Subscription.start(
            SubscriptionId.of("sub-1"), BASIC, BillingPeriod.monthly(YearMonth.of(2026, 6)));
    repository.save(subscription);
    return subscription;
  }

  @Test
  void cancelsOnTheFirstDayCreditingTheWholeMonth() {
    // Hand computation: a cancellation on day 1 settles 30 of 30 days: credit 10.00, charge 0.00.
    subscribed();
    CancelSubscription.Result result =
        cancelSubscription.cancel(
            new CancelSubscription.Command(SubscriptionId.of("sub-1"), LocalDate.of(2026, 6, 1)));
    assertFalse(result.subscription().isActive());
    assertEquals(Money.of("10.00", "USD"), result.proration().credit());
    assertEquals(Money.of("0.00", "USD"), result.proration().charge());
    assertEquals(Money.of("-10.00", "USD"), result.proration().net());
    assertFalse(repository.stored.get(SubscriptionId.of("sub-1")).isActive());
    assertInstanceOf(
        DomainEvent.SubscriptionCancelled.class,
        publisher.published.get(publisher.published.size() - 1));
  }

  @Test
  void rejectsAnUnknownSubscription() {
    InvalidInputException error =
        assertThrows(
            InvalidInputException.class,
            () ->
                cancelSubscription.cancel(
                    new CancelSubscription.Command(
                        SubscriptionId.of("ghost"), LocalDate.of(2026, 6, 1))));
    assertEquals("unknown_subscription", error.code());
  }

  @Test
  void rejectsCancellingTwice() {
    repository.save(subscribed().cancel(LocalDate.of(2026, 6, 30)));
    assertThrows(
        SubscriptionStateException.class,
        () ->
            cancelSubscription.cancel(
                new CancelSubscription.Command(
                    SubscriptionId.of("sub-1"), LocalDate.of(2026, 6, 30))));
    assertTrue(publisher.published.isEmpty());
  }

  @Test
  void rejectsNullCommand() {
    assertThrows(NullPointerException.class, () -> cancelSubscription.cancel(null));
  }
}
