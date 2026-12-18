package org.team11785.starforge.vision.trust;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.TestObservations;

class DistanceSquaredStdDevModelTest {
  private static final double LINEAR_BASELINE = 0.02;
  private static final double ANGULAR_BASELINE = 0.06;
  private static final double MEGATAG_2_LINEAR = 0.5;
  private static final double MULTI_TAG_LINEAR = 0.8;
  private static final double EPSILON = 1e-12;

  private final DistanceSquaredStdDevModel model =
      new DistanceSquaredStdDevModel(
          LINEAR_BASELINE,
          ANGULAR_BASELINE,
          new ObservationTrust(MEGATAG_2_LINEAR, Double.POSITIVE_INFINITY),
          new ObservationTrust(MULTI_TAG_LINEAR, 1.0),
          new ObservationTrust(1.0, 1.0));
  private final VisionStdDevs out = new VisionStdDevs();

  @Test
  void growsWithDistanceSquared() {
    model.estimate(TestObservations.typed(PoseObservationType.PHOTONVISION, 1, 3.0), 1.0, out);

    assertEquals(LINEAR_BASELINE * 9.0, out.linearMeters(), EPSILON);
    assertEquals(ANGULAR_BASELINE * 9.0, out.angularRadians(), EPSILON);
  }

  @Test
  void multiTagDividesByTagCountAndUsesItsOwnTrust() {
    model.estimate(TestObservations.typed(PoseObservationType.PHOTONVISION, 3, 3.0), 1.0, out);

    assertEquals(LINEAR_BASELINE * 9.0 / 3.0 * MULTI_TAG_LINEAR, out.linearMeters(), EPSILON);
  }

  @Test
  void megaTag2IgnoresHeadingAndIsTrustedMoreForPosition() {
    model.estimate(TestObservations.typed(PoseObservationType.MEGATAG_2, 2, 2.0), 1.0, out);

    assertEquals(LINEAR_BASELINE * 4.0 / 2.0 * MEGATAG_2_LINEAR, out.linearMeters(), EPSILON);
    assertTrue(Double.isInfinite(out.angularRadians()));
  }

  @Test
  void cameraFactorScalesBoth() {
    model.estimate(TestObservations.typed(PoseObservationType.PHOTONVISION, 1, 1.0), 2.0, out);

    assertEquals(LINEAR_BASELINE * 2.0, out.linearMeters(), EPSILON);
    assertEquals(ANGULAR_BASELINE * 2.0, out.angularRadians(), EPSILON);
  }

  @Test
  void zeroDistanceMegaTag2StaysInfiniteNotNaN() {
    model.estimate(TestObservations.typed(PoseObservationType.MEGATAG_2, 1, 0.0), 1.0, out);

    assertTrue(Double.isInfinite(out.angularRadians()));
  }

  @Test
  void matrixHasXYAndHeading() {
    out.set(0.1, 0.2);

    assertEquals(0.1, out.asMatrix().get(0, 0), EPSILON);
    assertEquals(0.1, out.asMatrix().get(1, 0), EPSILON);
    assertEquals(0.2, out.asMatrix().get(2, 0), EPSILON);
  }
}
