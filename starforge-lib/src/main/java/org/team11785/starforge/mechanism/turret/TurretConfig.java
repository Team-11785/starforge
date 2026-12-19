package org.team11785.starforge.mechanism.turret;

import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * A turret. Angles are radians, counter-clockwise seen from above, 0 where the turret points along
 * {@code mountYawRadians} on the robot.
 *
 * @param name the log prefix, for example "Turret"
 * @param momentOfInertiaKgMetersSquared about the turret axis
 * @param cableWrap the soft limits; may span more than 2π, for example ±270°
 * @param startingAngleRadians where the turret is at boot; the rotor sensor is seeded with it
 * @param toleranceRadians how close counts as at the goal
 * @param trackingWindowRadians goals closer than this are tracked with a position loop and a
 *     velocity feedforward; farther ones (an unwind, a new target) use the Motion Magic profile
 * @param mountYawRadians which way turret angle 0 points on the robot: 0 forward, π backward
 */
public record TurretConfig(
    String name,
    MotorGroupConfig motors,
    double momentOfInertiaKgMetersSquared,
    SoftLimits cableWrap,
    double startingAngleRadians,
    double toleranceRadians,
    double trackingWindowRadians,
    double mountYawRadians,
    MechanismGains gains,
    MotionConstraints motion) {}
