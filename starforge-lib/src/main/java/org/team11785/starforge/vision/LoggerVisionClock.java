package org.team11785.starforge.vision;

import org.littletonrobotics.junction.Logger;

/** AdvantageKit's loop timestamp, so replay sees the same "now" the robot saw. */
public class LoggerVisionClock implements VisionClock {
  private static final double NANOSECONDS_PER_SECOND = 1e9;

  @Override
  public double nowSeconds() {
    return Logger.getTimestampNanos() / NANOSECONDS_PER_SECOND;
  }
}
