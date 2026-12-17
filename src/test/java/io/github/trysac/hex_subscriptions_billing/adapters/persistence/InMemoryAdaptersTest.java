package io.github.trysac.hex_subscriptions_billing.adapters.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.model.BillingPeriod;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.YearMonth;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests of the in-memory outbound adapters. */
class InMemoryAdaptersTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
  private static final Plan PRO = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));

  private static Subscription subscription(String id) {
    return Subscription.start(
        SubscriptionId.of(id), BASIC, BillingPeriod.monthly(YearMonth.of(2026, 6)));
  }

  @Test
  void repositoryFindsWhatWasSavedAndOverwritesIt() {
    InMemorySubscriptionRepository repository = new InMemorySubscriptionRepository();
    assertTrue(repository.find(SubscriptionId.of("sub-1")).isEmpty());
    repository.save(subscription("sub-1"));
    assertEquals(BASIC, repository.find(SubscriptionId.of("sub-1")).orElseThrow().plan());
    repository.save(subscription("sub-1").changeTo(PRO, java.time.LocalDate.of(2026, 6, 16)));
    assertEquals(PRO, repository.find(SubscriptionId.of("sub-1")).orElseThrow().plan());
    assertEquals(1, repository.size());
  }

  @Test
  void repositoryRejectsNulls() {
    InMemorySubscriptionRepository repository = new InMemorySubscriptionRepository();
    assertThrows(NullPointerException.class, () -> repository.find(null));
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }

  @Test
  void catalogueListsThePlansItWasGiven() {
    InMemoryPlanCatalogue catalogue = new InMemoryPlanCatalogue(BASIC, PRO);
    assertEquals(Optional.of(BASIC), catalogue.plan(Plan.Code.of("basic-10")));
    assertEquals(Optional.of(PRO), catalogue.plan(Plan.Code.of("pro-30")));
    assertTrue(catalogue.plan(Plan.Code.of("nope")).isEmpty());
    assertThrows(NullPointerException.class, () -> catalogue.plan(null));
    assertThrows(NullPointerException.class, () -> new InMemoryPlanCatalogue((Plan[]) null));
  }
}
