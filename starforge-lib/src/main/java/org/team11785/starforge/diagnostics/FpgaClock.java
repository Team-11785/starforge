package org.team11785.starforge.diagnostics;

import org.wpilib.system.RobotController;

/**
 * The Systemcore FPGA timer, read live. Only for measurements that are never fed back into control,
 * such as loop stage timing: replay does not reproduce it. Control logic uses {@link
 * ReplayedClock}.
 */
public class FpgaClock implements MicrosecondClock {
  @Override
  public long nowMicroseconds() {
    return RobotController.getMonotonicTime() / NANOSECONDS_PER_MICROSECOND;
  }
}
