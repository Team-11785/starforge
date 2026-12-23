package org.team11785.starforge.swerve.setpoint;

import org.wpilib.math.kinematics.ChassisVelocities;

/** Turns the velocity a command asks for into the one the drive runs this loop. */
public interface SetpointPlanner {
  /**
   * @param previous the robot-relative velocity of the last loop's setpoint
   * @param requested the robot-relative velocity wanted now, within the drive's top speed
   */
  DriveSetpoint plan(ChassisVelocities previous, ChassisVelocities requested, double loopSeconds);
}
