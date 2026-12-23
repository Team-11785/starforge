package org.team11785.starforge.swerve.setpoint;

import org.wpilib.math.kinematics.ChassisAccelerations;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * One loop's robot-relative goal for the drive.
 *
 * @param accelerations what the drive motors must push for, on top of holding the velocity
 */
public record DriveSetpoint(ChassisVelocities velocities, ChassisAccelerations accelerations) {}
