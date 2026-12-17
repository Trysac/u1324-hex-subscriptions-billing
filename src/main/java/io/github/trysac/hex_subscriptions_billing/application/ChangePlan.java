package io.github.trysac.hex_subscriptions_billing.application;

import io.github.trysac.hex_subscriptions_billing.application.port.DomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.application.port.PlanCatalogue;
import io.github.trysac.hex_subscriptions_billing.application.port.SubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.PlanChange;
import io.github.trysac.hex_subscriptions_billing.domain.model.Proration;
import io.github.trysac.hex_subscriptions_billing.domain.model.ProrationPolicy;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.LocalDate;
import java.util.Objects;

/** The use case that moves a subscription to another plan and prices the change. */
public final class ChangePlan {

  /**
   * The command: which subscription, to which plan, effective when.
   *
   * @param id the subscription to move
   * @param newPlanCode the code of the target plan
   * @param effectiveDate the day the change takes effect
   */
  public record Command(SubscriptionId id, Plan.Code newPlanCode, LocalDate effectiveDate) {

    /**
     * Creates the command.
     *
     * @param id the identity of the subscription
     * @param newPlanCode the plan the customer wants
     * @param effectiveDate the day the change takes effect
     */
    public Command {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(newPlanCode, "newPlanCode");
      Objects.requireNonNull(effectiveDate, "effectiveDate");
    }
  }

  /**
   * The outcome: the moved subscription and the proration of the change.
   *
   * @param subscription the moved subscription
   * @param proration the proration of the change
   */
  public record Result(Subscription subscription, Proration proration) {}

  private final SubscriptionRepository repository;
  private final PlanCatalogue catalogue;
  private final DomainEventPublisher publisher;
  private final ProrationPolicy policy;

  /**
   * Creates the use case.
   *
   * @param repository where subscriptions live
   * @param catalogue where plans are listed
   * @param publisher where domain events go
   * @param policy the proration policy that prices the change
   */
  public ChangePlan(
      SubscriptionRepository repository,
      PlanCatalogue catalogue,
      DomainEventPublisher publisher,
      ProrationPolicy policy) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.catalogue = Objects.requireNonNull(catalogue, "catalogue");
    this.publisher = Objects.requireNonNull(publisher, "publisher");
    this.policy = Objects.requireNonNull(policy, "policy");
  }

  /**
   * Moves the subscription and prices the change.
   *
   * @param command the command
   * @return the moved subscription and its proration
   * @throws
   *     io.github.trysac.hex_subscriptions_billing.domain.exception.SubscriptionsBillingException
   *     when the subscription or the plan is unknown, or the change is not allowed
   */
  public Result change(Command command) {
    Objects.requireNonNull(command, "command");
    Subscription current = requireSubscription(command.id());
    Plan newPlan =
        catalogue
            .plan(command.newPlanCode())
            .orElseThrow(
                () ->
                    InvalidInputException.malformed(
                        "unknown_plan", "plan", command.newPlanCode().value()));
    PlanChange change = PlanChange.between(current.plan(), newPlan);
    Proration proration = policy.prorate(change, current.period(), command.effectiveDate());
    Subscription moved = current.changeTo(newPlan, command.effectiveDate());
    repository.save(moved);
    moved
        .events()
        .subList(current.events().size(), moved.events().size())
        .forEach(publisher::publish);
    return new Result(moved, proration);
  }

  private Subscription requireSubscription(SubscriptionId id) {
    return repository
        .find(id)
        .orElseThrow(
            () ->
                InvalidInputException.malformed(
                    "unknown_subscription", "subscription", id.value()));
  }
}
