package org.team11785.starforge.mechanism.flywheel;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;

/**
 * A velocity-controlled flywheel. Velocities are output radians per second.
 *
 * @param name the log prefix, for example "Shooter"
 * @param momentOfInertiaKgMetersSquared of everything spinning, at the output
 * @param toleranceRadiansPerSecond how close counts as at speed
 */
public record FlywheelConfig(
    String name,
    MotorGroupConfig motors,
    double momentOfInertiaKgMetersSquared,
    double toleranceRadiansPerSecond,
    MechanismGains gains) {}
