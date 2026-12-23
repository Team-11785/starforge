package org.team11785.starforge.mechanism.sim;

import org.wpilib.system.RobotController;

/** The robot's simulated battery voltage, which sags if the robot runs a battery sim. */
public class RobotControllerBattery implements BatteryVoltage {
  @Override
  public double volts() {
    return RobotController.getBatteryVoltage();
  }
}
