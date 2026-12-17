package io.github.trysac.hex_subscriptions_billing.domain.exception;

import java.io.Serial;

/**
 * Raised when an operation is not allowed in the current lifecycle state of a subscription.
 *
 * <p>A cancelled subscription accepts no further plan change or cancellation; the error carries the
 * code {@code subscription_not_active}.
 */
public final class SubscriptionStateException extends SubscriptionsBillingException {

  @Serial private static final long serialVersionUID = 1L;

  /**
   * Creates the error.
   *
   * @param code the stable machine-readable code
   * @param message the human-readable message
   */
  public SubscriptionStateException(String code, String message) {
    super(code, message);
  }
}
