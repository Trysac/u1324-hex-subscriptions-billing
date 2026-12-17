package io.github.trysac.hex_subscriptions_billing.application.port;

import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;

/** Outbound port: where domain events go once an aggregate raised them. */
public interface DomainEventPublisher {

  /**
   * Publishes one domain event.
   *
   * @param event the event raised by an aggregate
   */
  void publish(DomainEvent event);
}
