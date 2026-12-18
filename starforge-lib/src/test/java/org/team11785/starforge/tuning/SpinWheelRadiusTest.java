package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SpinWheelRadiusTest {
  private static final double EPSILON = 1e-12;

  @Test
  void averagesAbsoluteWheelTravel() {
    double[] start = {0.0, 1.0, 2.0, 3.0};
    double[] end = {10.0, -9.0, 12.0, 13.0};
    assertEquals(10.0, SpinWheelRadius.averageWheelDeltaRadians(start, end), EPSILON);
  }

  @Test
  void radiusIsRobotTurnTimesBaseRadiusOverWheelTurn() {
    double robotTurnRadians = 2.0 * Math.PI;
    double driveBaseRadiusMeters = 0.4;
    double wheelDeltaRadians = 2.0 * Math.PI * driveBaseRadiusMeters / 0.05;
    assertEquals(
        0.05,
        SpinWheelRadius.wheelRadiusMeters(
            robotTurnRadians, driveBaseRadiusMeters, wheelDeltaRadians),
        EPSILON);
  }
}
