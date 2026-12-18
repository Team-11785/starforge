package org.team11785.starforge.swerve.sim;

/**
 * The robot body as the physics sim sees it: how heavy it is, how big its bumpers are, and how well
 * its wheels grip the carpet.
 *
 * @param bumperLengthMeters front to back, bumpers included
 * @param bumperWidthMeters left to right, bumpers included
 * @param wheelCoefficientOfFriction tread grip on carpet; past it the wheels slip
 * @param steerInertiaKgMetersSquared everything that turns with one module's steering. maple-sim
 *     integrates it explicitly at 250 Hz, so values much under its 0.005 lower bound go unstable
 *     and turn the steering angle into NaN
 */
public record ChassisPhysics(
    double massKilograms,
    double bumperLengthMeters,
    double bumperWidthMeters,
    double wheelCoefficientOfFriction,
    double steerInertiaKgMetersSquared) {}
