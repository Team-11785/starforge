package org.team11785.starforge.mechanism.elevator;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * An elevator. Heights are carriage travel in meters along the mast; the elevator boots at the
 * bottom of its travel.
 *
 * @param name the log prefix, for example "Elevator"
 * @param drumRadiusMeters radius of the spool or sprocket the rigging wraps around
 * @param movingMassKg everything the motors lift (carriage plus stages, as the motors feel it)
 * @param mastAngleRadians the mast's angle from horizontal (π/2 is vertical)
 * @param travel the soft limits; the minimum is also the boot height
 * @param toleranceMeters how close counts as at the goal
 */
public record ElevatorConfig(
    String name,
    MotorGroupConfig motors,
    double drumRadiusMeters,
    double movingMassKg,
    double mastAngleRadians,
    SoftLimits travel,
    double toleranceMeters,
    MechanismGains gains,
    MotionConstraints motion) {}
