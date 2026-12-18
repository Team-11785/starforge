package org.team11785.starforge.mechanism.roller;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;

/**
 * A roller, intake or indexer run by voltage or velocity. Velocities are output radians per second.
 *
 * @param name the log prefix, for example "Intake"
 * @param momentOfInertiaKgMetersSquared of the rollers, at the output
 */
public record RollerConfig(
    String name,
    MotorGroupConfig motors,
    double momentOfInertiaKgMetersSquared,
    MechanismGains gains) {}
