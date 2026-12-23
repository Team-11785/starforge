package org.team11785.starforge.feedback.led.status;

import org.wpilib.system.RobotController;

/** The Systemcore's battery voltage and brownout flag, on the robot and in sim. */
public class BatteryIORobotController implements BatteryIO {
  @Override
  public void updateInputs(BatteryInputs inputs) {
    inputs.volts = RobotController.getBatteryVoltage();
    inputs.brownedOut = RobotController.isBrownedOut();
  }
}
