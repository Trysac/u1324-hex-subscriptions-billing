package io.github.trysac.hex_subscriptions_billing.application.port;

import io.github.trysac.hex_subscriptions_billing.domain.model.Plan;
import io.github.trysac.hex_subscriptions_billing.domain.model.Plan.Code;
import java.util.Optional;

/** Outbound port: the catalogue of plans a customer can subscribe to. */
public interface PlanCatalogue {

  /**
   * Looks a plan up by code.
   *
   * @param code the stable code of the plan
   * @return the plan, or empty when the catalogue holds no such plan
   */
  Optional<Plan> plan(Code code);
}
