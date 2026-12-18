package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class WheelRadiusCorrectionTest {
  private static final double CURRENT_RADIUS_METERS = 0.05;
  private static final double EPSILON = 1e-12;

  @Test
  void robotWentFartherThanOdometryMeansBiggerWheel() {
    assertEquals(
        0.0505,
        WheelRadiusCorrection.correctedRadiusMeters(CURRENT_RADIUS_METERS, 3.0, 3.03),
        EPSILON);
  }

  @Test
  void robotWentShorterThanOdometryMeansSmallerWheel() {
    assertEquals(
        0.045,
        WheelRadiusCorrection.correctedRadiusMeters(CURRENT_RADIUS_METERS, 3.0, 2.7),
        EPSILON);
  }

  @Test
  void matchingDistancesKeepTheRadius() {
    assertEquals(
        CURRENT_RADIUS_METERS,
        WheelRadiusCorrection.correctedRadiusMeters(CURRENT_RADIUS_METERS, 3.0, 3.0),
        EPSILON);
  }

  @Test
  void missingMeasurementKeepsTheRadius() {
    assertEquals(
        CURRENT_RADIUS_METERS,
        WheelRadiusCorrection.correctedRadiusMeters(CURRENT_RADIUS_METERS, 3.0, 0.0),
        EPSILON);
    assertEquals(
        CURRENT_RADIUS_METERS,
        WheelRadiusCorrection.correctedRadiusMeters(CURRENT_RADIUS_METERS, 0.0, 3.0),
        EPSILON);
  }
}
