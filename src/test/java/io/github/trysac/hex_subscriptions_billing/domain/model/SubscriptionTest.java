package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.exception.SubscriptionStateException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests of the {@link Subscription} aggregate and its invariants. */
class SubscriptionTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
  private static final Plan PRO = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));

  private static Subscription started() {
    return Subscription.start(
        SubscriptionId.of("sub-1"), BASIC, BillingPeriod.monthly(YearMonth.of(2026, 6)));
  }

  @Test
  void startRaisesTheStartedEvent() {
    Subscription subscription = started();
    assertTrue(subscription.isActive());
    assertEquals(BASIC, subscription.plan());
    assertEquals(30, subscription.period().days());
    List<DomainEvent> events = subscription.events();
    assertEquals(1, events.size());
    DomainEvent.SubscriptionStarted started =
        assertInstanceOf(DomainEvent.SubscriptionStarted.class, events.get(0));
    assertEquals("sub-1", started.subscriptionId().value());
    assertEquals(BASIC, started.plan());
  }

  @Test
  void changeToRaisesThePlanChangedEventAndKeepsTheOriginal() {
    Subscription original = started();
    Subscription moved = original.changeTo(PRO, LocalDate.of(2026, 6, 16));
    assertEquals(PRO, moved.plan());
    assertTrue(moved.isActive());
    DomainEvent.SubscriptionPlanChanged changed =
        assertInstanceOf(
            DomainEvent.SubscriptionPlanChanged.class,
            moved.events().get(moved.events().size() - 1));
    assertInstanceOf(PlanChange.Upgrade.class, changed.change());
    // The aggregate is immutable: the original still holds one event and the old plan.
    assertEquals(1, original.events().size());
    assertEquals(BASIC, original.plan());
  }

  @Test
  void cancelRaisesTheCancelledEventAndEndsTheLifecycle() {
    Subscription cancelled = started().cancel(LocalDate.of(2026, 6, 30));
    assertFalse(cancelled.isActive());
    assertInstanceOf(
        DomainEvent.SubscriptionCancelled.class,
        cancelled.events().get(cancelled.events().size() - 1));
    SubscriptionStateException changeError =
        assertThrows(
            SubscriptionStateException.class,
            () -> cancelled.changeTo(PRO, LocalDate.of(2026, 6, 30)));
    assertEquals("subscription_not_active", changeError.code());
    assertThrows(
        SubscriptionStateException.class, () -> cancelled.cancel(LocalDate.of(2026, 6, 30)));
  }

  @Test
  void rejectsDatesOutsideThePeriod() {
    Subscription subscription = started();
    assertThrows(
        InvalidInputException.class, () -> subscription.changeTo(PRO, LocalDate.of(2026, 7, 1)));
    assertThrows(InvalidInputException.class, () -> subscription.cancel(LocalDate.of(2026, 5, 31)));
  }

  @Test
  void rejectsNullArguments() {
    Subscription subscription = started();
    assertThrows(
        NullPointerException.class,
        () -> Subscription.start(null, BASIC, BillingPeriod.monthly(YearMonth.of(2026, 6))));
    assertThrows(
        NullPointerException.class, () -> subscription.changeTo(null, LocalDate.of(2026, 6, 16)));
    assertThrows(NullPointerException.class, () -> subscription.changeTo(PRO, null));
    assertThrows(NullPointerException.class, () -> subscription.cancel(null));
  }
}
