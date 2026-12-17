package io.github.trysac.hex_subscriptions_billing.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.application.CancelSubscription;
import io.github.trysac.hex_subscriptions_billing.application.ChangePlan;
import io.github.trysac.hex_subscriptions_billing.application.Subscribe;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Tests of the wiring: the whole hexagon runs end to end on the in-memory adapters. */
class BootstrapTest {

  private final Bootstrap.App app =
      Bootstrap.withPlans(
          new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD")),
          new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD")));

  @Test
  void wiresTheThreeUseCasesOnTheInMemoryAdapters() {
    app.subscribe()
        .subscribe(
            new Subscribe.Command(
                SubscriptionId.of("sub-1"), Plan.Code.of("basic-10"), YearMonth.of(2026, 6)));
    ChangePlan.Result changed =
        app.changePlan()
            .change(
                new ChangePlan.Command(
                    SubscriptionId.of("sub-1"), Plan.Code.of("pro-30"), LocalDate.of(2026, 6, 16)));
    assertEquals(Money.of("10.67", "USD"), changed.proration().net());
    CancelSubscription.Result cancelled =
        app.cancelSubscription()
            .cancel(
                new CancelSubscription.Command(
                    SubscriptionId.of("sub-1"), LocalDate.of(2026, 6, 21)));
    assertFalse(cancelled.subscription().isActive());
    // Three events were published in order: started, plan changed, cancelled.
    assertEquals(3, app.events().published().size());
  }

  @Test
  void rejectsNullPlans() {
    assertThrows(NullPointerException.class, () -> Bootstrap.withPlans((Plan[]) null));
  }
}
