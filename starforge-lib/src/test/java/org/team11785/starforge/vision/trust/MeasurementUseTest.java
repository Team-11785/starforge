package org.team11785.starforge.vision.trust;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MeasurementUseTest {
  private static final double LINEAR = 0.1;
  private static final double ANGULAR = 0.2;
  private static final double EPSILON = 1e-12;

  private final VisionStdDevs stdDevs = new VisionStdDevs();

  @Test
  void fullPoseKeepsBoth() {
    stdDevs.set(LINEAR, ANGULAR);
    new FullPoseUse().restrict(stdDevs);

    assertEquals(LINEAR, stdDevs.linearMeters(), EPSILON);
    assertEquals(ANGULAR, stdDevs.angularRadians(), EPSILON);
  }

  @Test
  void translationOnlyDropsHeading() {
    stdDevs.set(LINEAR, ANGULAR);
    new TranslationOnlyUse().restrict(stdDevs);

    assertEquals(LINEAR, stdDevs.linearMeters(), EPSILON);
    assertTrue(Double.isInfinite(stdDevs.angularRadians()));
  }

  @Test
  void headingOnlyDropsTranslation() {
    stdDevs.set(LINEAR, ANGULAR);
    new HeadingOnlyUse().restrict(stdDevs);

    assertTrue(Double.isInfinite(stdDevs.linearMeters()));
    assertEquals(ANGULAR, stdDevs.angularRadians(), EPSILON);
  }
}
