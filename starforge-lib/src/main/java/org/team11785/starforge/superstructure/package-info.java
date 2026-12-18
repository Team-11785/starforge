/**
 * Safe coordination of several mechanisms. Robots define {@link SuperstructureState}s (one goal per
 * joint) and the transitions allowed between them in a {@link StateGraph}; {@link GraphFollower}
 * follows the shortest path one edge at a time, moving joints in each edge's {@link EdgePlan}
 * order, checking {@link SafetyConstraint}s, homing first, and holding with an alert on a timeout.
 * {@link Superstructure} is the thin subsystem around it; commands are in {@code
 * superstructure.command}. All logic is plain Java so it is tested without WPILib natives.
 */
package org.team11785.starforge.superstructure;
