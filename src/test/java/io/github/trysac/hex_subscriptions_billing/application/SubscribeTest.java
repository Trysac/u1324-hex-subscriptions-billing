package io.github.trysac.hex_subscriptions_billing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Tests of the {@link Subscribe} use case with hand-written fakes of the ports. */
class SubscribeTest {

  private static final Plan BASIC = new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD"));

  private final Fakes.FakeRepository repository = new Fakes.FakeRepository();
  private final Fakes.FakeCatalogue catalogue = new Fakes.FakeCatalogue().offering(BASIC);
  private final Fakes.FakePublisher publisher = new Fakes.FakePublisher();

  private final Subscribe subscribe = new Subscribe(repository, catalogue, publisher);

  @Test
  void startsASubscriptionAndPublishesItsEvent() {
    Subscribe.Result result =
        subscribe.subscribe(
            new Subscribe.Command(
                SubscriptionId.of("sub-1"), Plan.Code.of("basic-10"), YearMonth.of(2026, 6)));
    assertEquals("sub-1", result.subscription().id().value());
    assertEquals(BASIC, result.subscription().plan());
    assertTrue(result.subscription().isActive());
    assertEquals(result.subscription(), repository.stored.get(SubscriptionId.of("sub-1")));
    assertEquals(1, publisher.published.size());
    assertInstanceOf(DomainEvent.SubscriptionStarted.class, publisher.published.get(0));
  }

  @Test
  void rejectsAnUnknownPlan() {
    InvalidInputException error =
        assertThrows(
            InvalidInputException.class,
            () ->
                subscribe.subscribe(
                    new Subscribe.Command(
                        SubscriptionId.of("sub-1"), Plan.Code.of("nope"), YearMonth.of(2026, 6))));
    assertEquals("unknown_plan", error.code());
    assertTrue(repository.stored.isEmpty());
    assertTrue(publisher.published.isEmpty());
  }

  @Test
  void rejectsNullCommand() {
    assertThrows(NullPointerException.class, () -> subscribe.subscribe(null));
  }
}
