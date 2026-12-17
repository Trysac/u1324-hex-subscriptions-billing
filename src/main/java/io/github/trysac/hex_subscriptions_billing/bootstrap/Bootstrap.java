package io.github.trysac.hex_subscriptions_billing.bootstrap;

import io.github.trysac.hex_subscriptions_billing.adapters.messaging.InMemoryDomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.adapters.persistence.InMemoryPlanCatalogue;
import io.github.trysac.hex_subscriptions_billing.adapters.persistence.InMemorySubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.adapters.web.SubscriptionFacade;
import io.github.trysac.hex_subscriptions_billing.application.CancelSubscription;
import io.github.trysac.hex_subscriptions_billing.application.ChangePlan;
import io.github.trysac.hex_subscriptions_billing.application.Subscribe;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.ProrationPolicy;
import java.util.Objects;

/**
 * Wiring: assembles the hexagon with its in-memory adapters.
 *
 * <p>Nothing here knows a framework; a real entry point (a main method, a Spring context) would
 * only call {@link #withPlans(Plan...)}.
 */
public final class Bootstrap {

  /**
   * The wired hexagon: the three use cases, the web facade and the event publisher.
   *
   * @param subscribe the subscribe use case
   * @param changePlan the change-plan use case
   * @param cancelSubscription the cancel use case
   * @param facade the framework-free web facade
   * @param events the in-memory event publisher
   */
  public record App(
      Subscribe subscribe,
      ChangePlan changePlan,
      CancelSubscription cancelSubscription,
      SubscriptionFacade facade,
      InMemoryDomainEventPublisher events) {}

  private Bootstrap() {}

  /**
   * Wires the hexagon with an in-memory store, the given plan catalogue and an in-memory event
   * publisher.
   *
   * @param plans the plans the catalogue lists
   * @return the wired application
   */
  public static App withPlans(Plan... plans) {
    Objects.requireNonNull(plans, "plans");
    InMemorySubscriptionRepository repository = new InMemorySubscriptionRepository();
    InMemoryPlanCatalogue catalogue = new InMemoryPlanCatalogue(plans);
    InMemoryDomainEventPublisher publisher = new InMemoryDomainEventPublisher();
    ProrationPolicy policy = new ProrationPolicy();
    Subscribe subscribe = new Subscribe(repository, catalogue, publisher);
    ChangePlan changePlan = new ChangePlan(repository, catalogue, publisher, policy);
    CancelSubscription cancelSubscription = new CancelSubscription(repository, publisher, policy);
    SubscriptionFacade facade = new SubscriptionFacade(subscribe, changePlan, cancelSubscription);
    return new App(subscribe, changePlan, cancelSubscription, facade, publisher);
  }
}
