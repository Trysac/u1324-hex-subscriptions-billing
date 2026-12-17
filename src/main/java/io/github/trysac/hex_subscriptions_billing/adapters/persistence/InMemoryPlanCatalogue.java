package io.github.trysac.hex_subscriptions_billing.adapters.persistence;

import io.github.trysac.hex_subscriptions_billing.application.port.PlanCatalogue;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan.Code;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Outbound adapter: lists plans from a fixed in-memory catalogue. */
public final class InMemoryPlanCatalogue implements PlanCatalogue {

  private final Map<Code, Plan> plans = new LinkedHashMap<>();

  /**
   * Creates the catalogue.
   *
   * @param plans the plans to list, in order
   */
  public InMemoryPlanCatalogue(Plan... plans) {
    Objects.requireNonNull(plans, "plans");
    for (Plan plan : plans) {
      this.plans.put(plan.code(), plan);
    }
  }

  @Override
  public Optional<Plan> plan(Code code) {
    Objects.requireNonNull(code, "code");
    return Optional.ofNullable(plans.get(code));
  }
}
