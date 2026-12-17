package io.github.trysac.hex_subscriptions_billing.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

/** Tests of the sealed interface {@link PlanChange} and its three cases. */
class PlanChangeTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));
  private static final Plan PRO = new Plan(Plan.Code.of("pro-30"), Money.of("30.00", "USD"));
  private static final Plan FREE = new Plan(Plan.Code.of("free"), Money.of("0.00", "USD"));

  @Test
  void betweenClassifiesByPrice() {
    PlanChange upgrade = PlanChange.between(BASIC, PRO);
    assertInstanceOf(PlanChange.Upgrade.class, upgrade);
    assertEquals(BASIC, upgrade.from());
    assertEquals(PRO, ((PlanChange.Upgrade) upgrade).to());

    PlanChange downgrade = PlanChange.between(PRO, BASIC);
    assertInstanceOf(PlanChange.Downgrade.class, downgrade);
    assertEquals(PRO, downgrade.from());
    assertEquals(BASIC, ((PlanChange.Downgrade) downgrade).to());
  }

  @Test
  void aFreePlanIsADowngrade() {
    assertInstanceOf(PlanChange.Downgrade.class, PlanChange.between(BASIC, FREE));
  }

  @Test
  void betweenRejectsSamePrice() {
    Plan other = new Plan(Plan.Code.of("other"), Money.of("10.00", "USD"));
    InvalidInputException error =
        assertThrows(InvalidInputException.class, () -> PlanChange.between(BASIC, other));
    assertEquals("plan_change_not_applicable", error.code());
  }

  @Test
  void upgradeMustRaiseThePrice() {
    assertThrows(InvalidInputException.class, () -> new PlanChange.Upgrade(PRO, BASIC));
    assertThrows(InvalidInputException.class, () -> new PlanChange.Upgrade(BASIC, BASIC));
  }

  @Test
  void downgradeMustLowerThePrice() {
    assertThrows(InvalidInputException.class, () -> new PlanChange.Downgrade(BASIC, PRO));
    assertThrows(InvalidInputException.class, () -> new PlanChange.Downgrade(BASIC, BASIC));
  }

  @Test
  void cancelKeepsThePlanInForce() {
    PlanChange.Cancel cancel = new PlanChange.Cancel(PRO);
    assertEquals(PRO, cancel.from());
  }

  @Test
  void rejectsNullPlans() {
    assertThrows(NullPointerException.class, () -> PlanChange.between(null, PRO));
    assertThrows(NullPointerException.class, () -> PlanChange.between(BASIC, null));
    assertThrows(NullPointerException.class, () -> new PlanChange.Upgrade(null, PRO));
    assertThrows(NullPointerException.class, () -> new PlanChange.Upgrade(BASIC, null));
    assertThrows(NullPointerException.class, () -> new PlanChange.Downgrade(null, BASIC));
    assertThrows(NullPointerException.class, () -> new PlanChange.Downgrade(PRO, null));
    assertThrows(NullPointerException.class, () -> new PlanChange.Cancel(null));
  }
}
