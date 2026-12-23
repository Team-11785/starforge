package org.team11785.starforge.tuning;

import org.wpilib.math.util.MathUtil;

/**
 * Adds up how far the robot has turned, counter-clockwise positive, across many full turns. Each
 * update must be less than half a turn after the previous one.
 */
public class TurnCounter {
  private static final double HALF_TURN_DEGREES = 180.0;

  private double lastHeadingDegrees = 0.0;
  private double totalDegrees = 0.0;

  public void reset(double headingDegrees) {
    lastHeadingDegrees = headingDegrees;
    totalDegrees = 0.0;
  }

  public void update(double headingDegrees) {
    totalDegrees +=
        MathUtil.inputModulus(
            headingDegrees - lastHeadingDegrees, -HALF_TURN_DEGREES, HALF_TURN_DEGREES);
    lastHeadingDegrees = headingDegrees;
  }

  public double totalDegrees() {
    return totalDegrees;
  }
}
