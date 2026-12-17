package io.github.trysac.hex_subscriptions_billing.adapters.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.model.Money;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import org.junit.jupiter.api.Test;

/** Tests of the in-memory event publisher. */
class InMemoryDomainEventPublisherTest {

  @Test
  void collectsEventsInOrder() {
    InMemoryDomainEventPublisher publisher = new InMemoryDomainEventPublisher();
    DomainEvent first =
        new DomainEvent.SubscriptionStarted(
            SubscriptionId.of("sub-1"),
            new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD")));
    DomainEvent second =
        new DomainEvent.SubscriptionCancelled(
            SubscriptionId.of("sub-1"),
            new Plan(Plan.Code.of("basic-10"), Money.of("10.00", "USD")),
            java.time.LocalDate.of(2026, 6, 30));
    publisher.publish(first);
    publisher.publish(second);
    assertEquals(java.util.List.of(first, second), publisher.published());
    // The returned list is a copy: mutating it does not touch the publisher.
    java.util.List<DomainEvent> snapshot = publisher.published();
    assertThrows(UnsupportedOperationException.class, snapshot::clear);
    assertEquals(2, publisher.published().size());
  }

  @Test
  void rejectsNullEvents() {
    assertThrows(
        NullPointerException.class, () -> new InMemoryDomainEventPublisher().publish(null));
  }
}
