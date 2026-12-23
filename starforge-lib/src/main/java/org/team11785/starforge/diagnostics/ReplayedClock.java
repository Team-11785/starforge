package org.team11785.starforge.diagnostics;

import org.littletonrobotics.junction.Logger;

/**
 * AdvantageKit's loop timestamp: the FPGA time at the start of the loop on the robot, and the
 * logged time in replay. The library's default for anything that decides what the robot does (edge
 * timeouts, homing, LED patterns, rumble pulses), so replay reproduces it.
 */
public class ReplayedClock implements MicrosecondClock {
  @Override
  public long nowMicroseconds() {
    return Logger.getTimestampNanos() / NANOSECONDS_PER_MICROSECOND;
  }
}
