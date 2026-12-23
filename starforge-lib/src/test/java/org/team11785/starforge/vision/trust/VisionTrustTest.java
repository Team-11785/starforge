package org.team11785.starforge.vision.trust;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;

class VisionTrustTest {
  private static final double FIELD_LENGTH_METERS = 16.541;
  private static final double FIELD_WIDTH_METERS = 8.069;
  private static final double HALF_LENGTH_METERS = FIELD_LENGTH_METERS / 2.0;
  private static final double HALF_WIDTH_METERS = FIELD_WIDTH_METERS / 2.0;
  private static final double TIMESTAMP_SECONDS = 1.0;
  private static final double MID_FIELD_X_METERS = 1.0;
  private static final double MID_FIELD_Y_METERS = -0.5;
  private static final double CLEAR_AMBIGUITY = 0.1;
  private static final double HIGH_AMBIGUITY = 0.5;
  private static final double ONE_METER = 1.0;
  private static final double TWO_METERS = 2.0;
  private static final double NO_CAMERA_FACTOR = 1.0;
  private static final double DOUBLE_CAMERA_FACTOR = 2.0;
  private static final double EPSILON = 1e-9;

  private final VisionTrust trust = new VisionTrust(FIELD_LENGTH_METERS, FIELD_WIDTH_METERS);

  @Test
  void acceptsAClearPoseOnTheField() {
    assertTrue(trust.isAccepted(observation(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, 0.0, 1)));
  }

  @Test
  void rejectsNoTags() {
    assertFalse(trust.isAccepted(observation(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, 0.0, 0)));
  }

  @Test
  void rejectsAnAmbiguousSingleTag() {
    assertFalse(trust.isAccepted(withAmbiguity(HIGH_AMBIGUITY, 1)));
  }

  @Test
  void acceptsHighAmbiguityWithSeveralTags() {
    assertTrue(trust.isAccepted(withAmbiguity(HIGH_AMBIGUITY, 2)));
  }

  @Test
  void acceptsTheExactAmbiguityLimit() {
    assertTrue(trust.isAccepted(withAmbiguity(VisionTrust.MAX_SINGLE_TAG_AMBIGUITY, 1)));
  }

  @Test
  void rejectsAPoseFloatingAboveTheFloor() {
    double tooHighMeters = VisionTrust.MAX_HEIGHT_ERROR_METERS + 0.1;
    assertFalse(
        trust.isAccepted(observation(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, tooHighMeters, 1)));
  }

  @Test
  void rejectsAPoseBelowTheFloor() {
    double tooLowMeters = -VisionTrust.MAX_HEIGHT_ERROR_METERS - 0.1;
    assertFalse(
        trust.isAccepted(observation(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, tooLowMeters, 1)));
  }

  @Test
  void rejectsPosesOffEachSideOfTheField() {
    assertFalse(
        trust.isAccepted(observation(-HALF_LENGTH_METERS - 0.1, MID_FIELD_Y_METERS, 0.0, 1)));
    assertFalse(
        trust.isAccepted(observation(HALF_LENGTH_METERS + 0.1, MID_FIELD_Y_METERS, 0.0, 1)));
    assertFalse(
        trust.isAccepted(observation(MID_FIELD_X_METERS, -HALF_WIDTH_METERS - 0.1, 0.0, 1)));
    assertFalse(trust.isAccepted(observation(MID_FIELD_X_METERS, HALF_WIDTH_METERS + 0.1, 0.0, 1)));
  }

  @Test
  void oneTagAtOneMeterGetsTheBaseline() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(ONE_METER, 1, PoseObservationType.MEGATAG_1), NO_CAMERA_FACTOR);
    assertEquals(VisionTrust.LINEAR_STD_DEV_BASELINE_METERS, stdDevs.linearMeters(), EPSILON);
    assertEquals(VisionTrust.ANGULAR_STD_DEV_BASELINE_RADIANS, stdDevs.angularRadians(), EPSILON);
  }

  @Test
  void trustFallsWithTheSquareOfDistance() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(TWO_METERS, 1, PoseObservationType.MEGATAG_1), NO_CAMERA_FACTOR);
    assertEquals(4 * VisionTrust.LINEAR_STD_DEV_BASELINE_METERS, stdDevs.linearMeters(), EPSILON);
  }

  @Test
  void moreTagsMeansMoreTrust() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(ONE_METER, 2, PoseObservationType.MEGATAG_1), NO_CAMERA_FACTOR);
    assertEquals(VisionTrust.LINEAR_STD_DEV_BASELINE_METERS / 2, stdDevs.linearMeters(), EPSILON);
  }

  @Test
  void cameraFactorScalesBoth() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(ONE_METER, 1, PoseObservationType.PHOTONVISION), DOUBLE_CAMERA_FACTOR);
    assertEquals(2 * VisionTrust.LINEAR_STD_DEV_BASELINE_METERS, stdDevs.linearMeters(), EPSILON);
    assertEquals(
        2 * VisionTrust.ANGULAR_STD_DEV_BASELINE_RADIANS, stdDevs.angularRadians(), EPSILON);
  }

  @Test
  void megaTag2TrustsPositionMoreAndHeadingNotAtAll() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(ONE_METER, 1, PoseObservationType.MEGATAG_2), NO_CAMERA_FACTOR);
    assertEquals(
        VisionTrust.LINEAR_STD_DEV_BASELINE_METERS * VisionTrust.MEGATAG_2_LINEAR_FACTOR,
        stdDevs.linearMeters(),
        EPSILON);
    assertEquals(Double.POSITIVE_INFINITY, stdDevs.angularRadians());
  }

  @Test
  void megaTag2HeadingStaysInfiniteForATagRightAtTheCamera() {
    MeasurementStdDevs stdDevs =
        trust.standardDeviations(
            atDistance(0.0, 1, PoseObservationType.MEGATAG_2), NO_CAMERA_FACTOR);
    assertEquals(Double.POSITIVE_INFINITY, stdDevs.angularRadians());
  }

  private static PoseObservation observation(
      double xMeters, double yMeters, double zMeters, int tagCount) {
    return new PoseObservation(
        TIMESTAMP_SECONDS,
        new Pose3d(xMeters, yMeters, zMeters, Rotation3d.ZERO),
        CLEAR_AMBIGUITY,
        tagCount,
        ONE_METER,
        PoseObservationType.MEGATAG_1);
  }

  private static PoseObservation withAmbiguity(double ambiguity, int tagCount) {
    return new PoseObservation(
        TIMESTAMP_SECONDS,
        new Pose3d(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, 0.0, Rotation3d.ZERO),
        ambiguity,
        tagCount,
        ONE_METER,
        PoseObservationType.MEGATAG_1);
  }

  private static PoseObservation atDistance(
      double distanceMeters, int tagCount, PoseObservationType type) {
    return new PoseObservation(
        TIMESTAMP_SECONDS,
        new Pose3d(MID_FIELD_X_METERS, MID_FIELD_Y_METERS, 0.0, Rotation3d.ZERO),
        CLEAR_AMBIGUITY,
        tagCount,
        distanceMeters,
        type);
  }
}
