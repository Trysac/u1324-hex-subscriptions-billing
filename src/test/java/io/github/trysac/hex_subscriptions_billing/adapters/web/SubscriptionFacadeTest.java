package io.github.trysac.hex_subscriptions_billing.adapters.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.bootstrap.Bootstrap;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import org.junit.jupiter.api.Test;

/** Tests of the framework-free web facade, driven through the wired hexagon. */
class SubscriptionFacadeTest {

  private final Bootstrap.App app =
      Bootstrap.withPlans(
          new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD")),
          new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD")));

  private final SubscriptionFacade facade = app.facade();

  @Test
  void subscribesChangesAndCancels() {
    assertEquals(
        "subscription sub-1 started on basic-10", facade.subscribe("sub-1", "basic-10", 2026, 6));
    // Hand computation of the upgrade on day 16 of 30: net 16.00 - 5.33 = 10.67.
    assertEquals(
        "subscription sub-1 moved to pro-30, net 10.67 USD",
        facade.changePlan("sub-1", "pro-30", 2026, 6, 16));
    // Hand computation of the cancellation on day 21: settles 11 days, credit 11.00, net -11.00.
    assertEquals(
        "subscription sub-1 cancelled, net -11.00 USD", facade.cancel("sub-1", 2026, 6, 21));
  }

  @Test
  void rejectsBadInput() {
    assertThrows(RuntimeException.class, () -> facade.subscribe("sub-1", "nope", 2026, 6));
    assertThrows(RuntimeException.class, () -> facade.changePlan("ghost", "pro-30", 2026, 6, 16));
  }
}
