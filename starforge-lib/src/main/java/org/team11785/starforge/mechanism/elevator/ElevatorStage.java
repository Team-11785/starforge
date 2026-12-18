package org.team11785.starforge.mechanism.elevator;

/**
 * One stage of an elevator's travel: from this height up, the carriage carries more stages, so the
 * friction, gravity and inertia gains and the moving mass change. Gains are in the closed loop's
 * unit (volts, or amps with torque-current control).
 *
 * @param startsAtMeters carriage travel where this stage begins
 * @param movingMassKg everything the motors lift in this stage, for the simulation
 * @param kS friction
 * @param kG gravity
 * @param kA per m/s²
 */
public record ElevatorStage(
    double startsAtMeters, double movingMassKg, double kS, double kG, double kA) {}
