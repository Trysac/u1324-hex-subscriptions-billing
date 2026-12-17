package io.github.trysac.hex_subscriptions_billing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

/** Tests of the {@link ChangePlan} use case with hand-written fakes of the ports. */
class ChangePlanTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
  private static final Plan PRO = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));

  private final Fakes.FakeRepository repository = new Fakes.FakeRepository();
  private final Fakes.FakePublisher publisher = new Fakes.FakePublisher();

  private final ChangePlan changePlan =
      new ChangePlan(
          repository,
          new Fakes.FakeCatalogue().offering(BASIC, PRO),
          publisher,
          new ProrationPolicy());

  private Subscription subscribed() {
    Subscription subscription =
        Subscription.start(
            SubscriptionId.of("sub-1"), BASIC, BillingPeriod.monthly(YearMonth.of(2026, 6)));
    repository.save(subscription);
    return subscription;
  }

  @Test
  void upgradesOnDay16OfA30DayPeriodCharging10_67() {
    // Hand computation: credit 5.33, charge 16.00, net 10.67, each line rounded half-even.
    subscribed();
    ChangePlan.Result result =
        changePlan.change(
            new ChangePlan.Command(
                SubscriptionId.of("sub-1"), Plan.Code.of("pro-30"), LocalDate.of(2026, 6, 16)));
    assertEquals(PRO, result.subscription().plan());
    assertEquals(Money.of("5.33", "USD"), result.proration().credit());
    assertEquals(Money.of("16.00", "USD"), result.proration().charge());
    assertEquals(Money.of("10.67", "USD"), result.proration().net());
    assertEquals(PRO, repository.stored.get(SubscriptionId.of("sub-1")).plan());
    assertInstanceOf(
        DomainEvent.SubscriptionPlanChanged.class,
        publisher.published.get(publisher.published.size() - 1));
  }

  @Test
  void rejectsAnUnknownSubscription() {
    InvalidInputException error =
        assertThrows(
            InvalidInputException.class,
            () ->
                changePlan.change(
                    new ChangePlan.Command(
                        SubscriptionId.of("ghost"),
                        Plan.Code.of("pro-30"),
                        LocalDate.of(2026, 6, 16))));
    assertEquals("unknown_subscription", error.code());
  }

  @Test
  void rejectsAnUnknownPlan() {
    subscribed();
    InvalidInputException error =
        assertThrows(
            InvalidInputException.class,
            () ->
                changePlan.change(
                    new ChangePlan.Command(
                        SubscriptionId.of("sub-1"),
                        Plan.Code.of("nope"),
                        LocalDate.of(2026, 6, 16))));
    assertEquals("unknown_plan", error.code());
    assertEquals(BASIC, repository.stored.get(SubscriptionId.of("sub-1")).plan());
  }

  @Test
  void rejectsChangingACancelledSubscription() {
    repository.save(subscribed().cancel(LocalDate.of(2026, 6, 30)));
    assertThrows(
        SubscriptionStateException.class,
        () ->
            changePlan.change(
                new ChangePlan.Command(
                    SubscriptionId.of("sub-1"),
                    Plan.Code.of("pro-30"),
                    LocalDate.of(2026, 6, 30))));
  }

  @Test
  void rejectsNullCommand() {
    assertThrows(NullPointerException.class, () -> changePlan.change(null));
  }
}
