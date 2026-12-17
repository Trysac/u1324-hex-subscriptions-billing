/**
 * Subscriptions and billing modelled with domain-driven design inside a hexagonal architecture.
 *
 * <p>The library is one Maven module whose four layers are packages:
 *
 * <ul>
 *   <li>{@code domain} - amounts, periods, plans, proration and the subscription aggregate; pure
 *       Java, importing nothing outside {@code java.*};
 *   <li>{@code application} - the use cases {@code Subscribe}, {@code ChangePlan} and {@code
 *       CancelSubscription}, their ports and their services;
 *   <li>{@code adapters} - inbound and outbound adapters: a framework-free web facade, an in-memory
 *       subscription store, an in-memory plan catalogue and an in-memory event publisher;
 *   <li>{@code bootstrap} - the wiring that assembles a runnable application.
 * </ul>
 *
 * <p>Dependencies always point inward: the domain knows nothing, the application knows the domain,
 * adapters and bootstrap know both, and the {@code architecture} tests keep it that way.
 */
package io.github.trysac.hex_subscriptions_billing;
