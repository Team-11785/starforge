package org.team11785.starforge.swerve.pathplanner;

import edu.wpi.first.math.system.plant.DCMotor;

/**
 * The robot as PathPlanner models it, plus the path-following gains. Wheel size, gearing, top speed
 * and module positions come from the drive's {@code DriveConfig}.
 *
 * @param driveMotor one drive motor before the gearbox, e.g. {@code DCMotor.getKrakenX60Foc(1)}
 * @param translationKp meters per second per meter of path error
 * @param rotationKp radians per second per radian of heading error
 */
public record PathPlannerSettings(
    double robotMassKilograms,
    double momentOfInertiaKgMetersSquared,
    double wheelCoefficientOfFriction,
    DCMotor driveMotor,
    double translationKp,
    double rotationKp) {}
