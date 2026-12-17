package io.github.trysac.hex_subscriptions_billing.adapters.messaging;

import io.github.trysac.hex_subscriptions_billing.application.port.DomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Outbound adapter: collects published domain events in memory, for tests and demos. */
public final class InMemoryDomainEventPublisher implements DomainEventPublisher {

  private final List<DomainEvent> published = new ArrayList<>();

  /** Creates the empty publisher. */
  public InMemoryDomainEventPublisher() {}

  @Override
  public void publish(DomainEvent event) {
    Objects.requireNonNull(event, "event");
    published.add(event);
  }

  /**
   * Returns every event published so far, in order.
   *
   * @return the published events
   */
  public List<DomainEvent> published() {
    return List.copyOf(published);
  }
}
