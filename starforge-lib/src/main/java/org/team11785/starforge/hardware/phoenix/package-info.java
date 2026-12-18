/**
 * Talon FX plumbing shared by every mechanism IO. {@link TalonFXMotorGroup} drives a leader and
 * optional follower; {@link TalonFXConfigFactory} turns the records in {@code mechanism.config}
 * into a {@code TalonFXConfiguration} in mechanism rotations. Every IO registers its signals with
 * {@link PhoenixSignals}, which the robot refreshes once per loop per CAN bus.
 */
package org.team11785.starforge.hardware.phoenix;
