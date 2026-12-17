package io.github.trysac.hex_subscriptions_billing.domain.model;

import io.github.trysac.hex_subscriptions_billing.domain.exception.InvalidInputException;
import java.util.Objects;

/**
 * A change of plan, sealed to the three changes the domain understands: an {@link Upgrade}, a
 * {@link Downgrade} and a {@link Cancel}.
 *
 * <p>Every change knows the plan it starts from, so a pattern-matching switch over this sealed type
 * is exhaustive without a default branch.
 */
public sealed interface PlanChange
    permits PlanChange.Upgrade, PlanChange.Downgrade, PlanChange.Cancel {

  /**
   * Returns the plan the subscription is on before the change.
   *
   * @return the plan in force before the change
   */
  Plan from();

  /**
   * Classifies a move from one plan to another.
   *
   * @param from the plan currently in force
   * @param to the plan the customer wants
   * @return an {@link Upgrade} when {@code to} costs more, a {@link Downgrade} when it costs less
   * @throws InvalidInputException when both plans cost the same
   */
  static PlanChange between(Plan from, Plan to) {
    Objects.requireNonNull(from, "from");
    Objects.requireNonNull(to, "to");
    int comparison = to.monthlyPrice().compareTo(from.monthlyPrice());
    if (comparison == 0) {
      throw new InvalidInputException(
          "plan_change_not_applicable",
          "plan " + to.code().value() + " costs the same as plan " + from.code().value());
    }
    return comparison > 0 ? new Upgrade(from, to) : new Downgrade(from, to);
  }

  /**
   * A change to a more expensive plan.
   *
   * @param from the plan currently in force
   * @param to the more expensive plan
   */
  record Upgrade(Plan from, Plan to) implements PlanChange {

    /**
     * Creates the change.
     *
     * @param from the plan currently in force
     * @param to the more expensive plan
     * @throws InvalidInputException when {@code to} does not cost more than {@code from}
     */
    public Upgrade {
      Objects.requireNonNull(from, "from");
      Objects.requireNonNull(to, "to");
      if (to.monthlyPrice().compareTo(from.monthlyPrice()) <= 0) {
        throw new InvalidInputException(
            "invalid_plan_change", "an upgrade must raise the monthly price");
      }
    }
  }

  /**
   * A change to a cheaper plan.
   *
   * @param from the plan currently in force
   * @param to the cheaper plan
   */
  record Downgrade(Plan from, Plan to) implements PlanChange {

    /**
     * Creates the change.
     *
     * @param from the plan currently in force
     * @param to the cheaper plan
     * @throws InvalidInputException when {@code to} does not cost less than {@code from}
     */
    public Downgrade {
      Objects.requireNonNull(from, "from");
      Objects.requireNonNull(to, "to");
      if (to.monthlyPrice().compareTo(from.monthlyPrice()) >= 0) {
        throw new InvalidInputException(
            "invalid_plan_change", "a downgrade must lower the monthly price");
      }
    }
  }

  /**
   * The end of the subscription.
   *
   * @param from the plan currently in force
   */
  record Cancel(Plan from) implements PlanChange {

    /**
     * Creates the cancellation.
     *
     * @param from the plan currently in force
     */
    public Cancel {
      Objects.requireNonNull(from, "from");
    }
  }
}
