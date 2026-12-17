package io.github.trysac.hex_subscriptions_billing.application;

import io.github.trysac.hex_subscriptions_billing.application.port.DomainEventPublisher;
import io.github.trysac.hex_subscriptions_billing.application.port.SubscriptionRepository;
import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import io.github.trysac.hex_subscriptions_billing.domain.model.PlanChange;
import io.github.trysac.hex_subscriptions_billing.domain.model.Proration;
import io.github.trysac.hex_subscriptions_billing.domain.model.ProrationPolicy;
import io.github.trysac.hex_subscriptions_billing.domain.model.Subscription;
import io.github.trysac.hex_subscriptions_billing.domain.model.SubscriptionId;
import java.time.LocalDate;
import java.util.Objects;

/** The use case that ends a subscription and prices the credit. */
public final class CancelSubscription {

  /**
   * The command: which subscription, effective when.
   *
   * @param id the subscription to cancel
   * @param effectiveDate the day the cancellation takes effect
   */
  public record Command(SubscriptionId id, LocalDate effectiveDate) {

    /**
     * Creates the command.
     *
     * @param id the identity of the subscription
     * @param effectiveDate the day the cancellation takes effect
     */
    public Command {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(effectiveDate, "effectiveDate");
    }
  }

  /**
   * The outcome: the cancelled subscription and the proration of the credit.
   *
   * @param subscription the cancelled subscription
   * @param proration the proration of the credit
   */
  public record Result(Subscription subscription, Proration proration) {}

  private final SubscriptionRepository repository;
  private final DomainEventPublisher publisher;
  private final ProrationPolicy policy;

  /**
   * Creates the use case.
   *
   * @param repository where subscriptions live
   * @param publisher where domain events go
   * @param policy the proration policy that prices the credit
   */
  public CancelSubscription(
      SubscriptionRepository repository, DomainEventPublisher publisher, ProrationPolicy policy) {
    this.repository = Objects.requireNonNull(repository, "repository");
    this.publisher = Objects.requireNonNull(publisher, "publisher");
    this.policy = Objects.requireNonNull(policy, "policy");
  }

  /**
   * Ends the subscription and prices the credit.
   *
   * @param command the command
   * @return the cancelled subscription and its proration
   * @throws
   *     io.github.trysac.hex_subscriptions_billing.domain.exception.SubscriptionsBillingException
   *     when the subscription is unknown or already cancelled
   */
  public Result cancel(Command command) {
    Objects.requireNonNull(command, "command");
    Subscription current =
        repository
            .find(command.id())
            .orElseThrow(
                () ->
                    InvalidInputException.malformed(
                        "unknown_subscription", "subscription", command.id().value()));
    Proration proration =
        policy.prorate(
            new PlanChange.Cancel(current.plan()), current.period(), command.effectiveDate());
    Subscription cancelled = current.cancel(command.effectiveDate());
    repository.save(cancelled);
    cancelled
        .events()
        .subList(current.events().size(), cancelled.events().size())
        .forEach(publisher::publish);
    return new Result(cancelled, proration);
  }
}
