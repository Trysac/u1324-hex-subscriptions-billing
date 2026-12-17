package io.github.trysac.hex_subscriptions_billing.adapters.persistence;

import io.github.trysac.hex_subscriptions_billing.application.port.SubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Outbound adapter: keeps subscriptions in memory, for tests and demos. */
public final class InMemorySubscriptionRepository implements SubscriptionRepository {

  private final Map<SubscriptionId, Subscription> subscriptions = new ConcurrentHashMap<>();

  /** Creates the empty store. */
  public InMemorySubscriptionRepository() {}

  @Override
  public Optional<Subscription> find(SubscriptionId id) {
    Objects.requireNonNull(id, "id");
    return Optional.ofNullable(subscriptions.get(id));
  }

  @Override
  public void save(Subscription subscription) {
    Objects.requireNonNull(subscription, "subscription");
    subscriptions.put(subscription.id(), subscription);
  }

  /**
   * Tells how many subscriptions the store holds.
   *
   * @return the number of stored subscriptions
   */
  public int size() {
    return subscriptions.size();
  }
}
