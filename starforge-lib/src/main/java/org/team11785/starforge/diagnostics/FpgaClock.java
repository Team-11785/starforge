package org.team11785.starforge.diagnostics;

import edu.wpi.first.wpilibj.RobotController;

/**
 * The roboRIO FPGA timer, read live. Only for measurements that are never fed back into control,
 * such as loop stage timing: replay does not reproduce it. Control logic uses {@link
 * ReplayedClock}.
 */
public class FpgaClock implements MicrosecondClock {
  @Override
  public long nowMicroseconds() {
    return RobotController.getFPGATime();
  }
}
