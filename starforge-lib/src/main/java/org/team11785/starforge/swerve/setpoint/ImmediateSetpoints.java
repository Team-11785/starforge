package org.team11785.starforge.swerve.setpoint;

import org.wpilib.math.kinematics.ChassisAccelerations;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Runs every request at once and leaves the ramp to the motors' current limits. */
public class ImmediateSetpoints implements SetpointPlanner {
  @Override
  public DriveSetpoint plan(
      ChassisVelocities previous, ChassisVelocities requested, double loopSeconds) {
    return new DriveSetpoint(requested, new ChassisAccelerations());
  }
}
