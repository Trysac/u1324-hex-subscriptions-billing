package io.github.trysac.hex_subscriptions_billing.application;

import io.github.trysac.hex_subscriptions_billing.application.port.DomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.application.port.PlanCatalogue;
import io.github.trysac.hex_subscriptions_billing.application.port.SubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.model.BillingPeriod;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.YearMonth;
import java.util.Objects;

/** The use case that starts a subscription on a plan for a month. */
public final class Subscribe {

  /**
   * The command: which subscription, on which plan, for which month.
   *
   * @param id the new subscription identity
   * @param planCode the code of the plan to start on
   * @param month the month the subscription starts in
   */
  public record Command(SubscriptionId id, Plan.Code planCode, YearMonth month) {

    /**
     * Creates the command.
     *
     * @param id the identity of the new subscription
     * @param planCode the plan to subscribe to
     * @param month the first billing month
     */
    public Command {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(planCode, "planCode");
      Objects.requireNonNull(month, "month");
    }
  }

  /**
   * The outcome of the use case.
   *
   * @param subscription the started subscription
   */
  public record Result(Subscription subscription) {}

  private final SubscriptionRepository repository;
  private final PlanCatalogue catalogue;
  private final DomainEventPublisher publisher;

  /**
   * Creates the use case.
   *
   * @param repository where subscriptions live
   * @param catalogue where plans are listed
   * @param publisher where domain events go
   */
  public Subscribe(
      SubscriptionRepository repository, PlanCatalogue catalogue, DomainEventPublisher publisher) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
    this.publisher = Objects.requireNonNull(publisher, "publisher");
  }

  /**
   * Starts the subscription.
   *
   * @param command the command
   * @return the started subscription
   * @throws InvalidInputException when the catalogue holds no such plan
   */
  public Result subscribe(Command command) {
    Objects.requireNonNull(command, "command");
    Plan plan =
        catalogue
            .plan(command.planCode())
            .orElseThrow(
                () ->
                    InvalidInputException.malformed(
                        "unknown_plan", "plan", command.planCode().value()));
    Subscription subscription =
        Subscription.start(command.id(), plan, BillingPeriod.monthly(command.month()));
    repository.save(subscription);
    subscription.events().forEach(publisher::publish);
    return new Result(subscription);
  }
}
