package org.team11785.starforge.feedback.led.status;

import edu.wpi.first.wpilibj.RobotController;

/** The roboRIO's battery voltage and brownout flag. */
public class RobotControllerBatteryMonitor implements BatteryMonitor {
  @Override
  public double voltage() {
    return RobotController.getBatteryVoltage();
  }

  @Override
  public boolean isBrownedOut() {
    return RobotController.isBrownedOut();
  }
}
