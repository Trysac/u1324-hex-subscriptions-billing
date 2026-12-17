package io.github.trysac.hex_subscriptions_billing.application;

import io.github.trysac.hex_subscriptions_billing.application.port.DomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.application.port.PlanCatalogue;
import io.github.trysac.hex_subscriptions_billing.application.port.SubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.domain.event.DomainEvent;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hand-written fakes of the outbound ports, shared by the application tests. */
final class Fakes {

  private Fakes() {}

  static final class FakeRepository implements SubscriptionRepository {
    final Map<SubscriptionId, Subscription> stored = new HashMap<>();

    @Override
    public Optional<Subscription> find(SubscriptionId id) {
      return Optional.ofNullable(stored.get(id));
    }

    @Override
    public void save(Subscription subscription) {
      stored.put(subscription.id(), subscription);
    }
  }

  static final class FakeCatalogue implements PlanCatalogue {
    private final Map<Plan.Code, Plan> plans = new HashMap<>();

    FakeCatalogue offering(Plan... plans) {
      for (Plan plan : plans) {
        this.plans.put(plan.code(), plan);
      }
      return this;
    }

    @Override
    public Optional<Plan> plan(Plan.Code code) {
      return Optional.ofNullable(plans.get(code));
    }
  }

  static final class FakePublisher implements DomainEventPublisher {
    final List<DomainEvent> published = new ArrayList<>();

    @Override
    public void publish(DomainEvent event) {
      published.add(event);
    }
  }
}
