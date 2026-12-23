/**
 * Homing against a hard stop. {@link HardStopHoming} drives slowly into the stop until {@link
 * StallDetector} sees the stall current (at near-zero speed) for several loops in a row, then sets
 * the encoder to the stop's position. It works on any {@link HomingTarget}; the elevator and pivot
 * implement {@link Homeable}, which the {@code HomeToHardStop} command takes. {@link
 * LimitSwitchHoming} homes on a Systemcore switch instead; both are {@link HomingProcedure}s, which
 * the {@code RunHoming} command runs.
 */
package org.team11785.starforge.mechanism.homing;
