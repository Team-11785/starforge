package org.team11785.starforge.swerve.path;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Where the robot should be at one moment, and how it should be moving across the field. */
public record PathSample(Pose2d pose, ChassisVelocities fieldVelocity) {}
