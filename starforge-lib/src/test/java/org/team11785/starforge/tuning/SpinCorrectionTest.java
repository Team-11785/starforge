package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SpinCorrectionTest {
  private static final double TARGET_DEGREES = 3600.0;
  private static final double EPSILON = 1e-12;

  @Test
  void perfectHeadingGivesOne() {
    assertEquals(1.0, SpinCorrection.correctionFactor(3600.0, TARGET_DEGREES, 0.0), EPSILON);
  }

  @Test
  void robotTurnedPastTheMarkMeansHeadingReadsLow() {
    assertEquals(
        3636.0 / 3600.0, SpinCorrection.correctionFactor(3600.0, TARGET_DEGREES, 36.0), EPSILON);
  }

  @Test
  void coastingIsIncludedInTheReportedTurn() {
    assertEquals(
        3600.0 / 3610.0, SpinCorrection.correctionFactor(3610.0, TARGET_DEGREES, 0.0), EPSILON);
  }

  @Test
  void noTurnYetGivesOne() {
    assertEquals(1.0, SpinCorrection.correctionFactor(0.0, TARGET_DEGREES, 5.0), EPSILON);
  }
}
