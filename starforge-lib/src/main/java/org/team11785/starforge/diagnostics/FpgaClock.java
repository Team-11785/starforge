package org.team11785.starforge.diagnostics;

import edu.wpi.first.wpilibj.RobotController;

/** The roboRIO FPGA timer. Never recorded as an input, so it cannot affect log replay. */
public class FpgaClock implements MicrosecondClock {
  @Override
  public long nowMicroseconds() {
    return RobotController.getFPGATime();
  }
}
