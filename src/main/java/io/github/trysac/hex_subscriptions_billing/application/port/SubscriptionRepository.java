package io.github.trysac.hex_subscriptions_billing.application.port;

import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.util.Optional;

/**
 * Outbound port: where subscriptions live.
 *
 * <p>The domain defines the aggregate; the application depends on this interface only, and an
 * adapter (in-memory today, a database tomorrow) implements it.
 */
public interface SubscriptionRepository {

  /**
   * Finds a subscription by identity.
   *
   * @param id the identity to look up
   * @return the subscription, or empty when it does not exist
   */
  Optional<Subscription> find(SubscriptionId id);

  /**
   * Saves a subscription, creating it or overwriting its state.
   *
   * @param subscription the subscription to persist
   */
  void save(Subscription subscription);
}
