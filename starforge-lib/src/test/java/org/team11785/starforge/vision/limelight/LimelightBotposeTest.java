package org.team11785.starforge.vision.limelight;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.networktables.TimestampedDoubleArray;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;

class LimelightBotposeTest {
  private static final long PUBLISHED_MICROSECONDS = 10_000_000;
  private static final double LATENCY_MS = 30.0;
  private static final double FIRST_TAG_AMBIGUITY = 0.2;
  private static final double EPSILON = 1e-9;

  /** x 3 m, y 4 m, z 0, yaw 90°, two tags (ids 25 and 26) 2.5 m away on average. */
  private static final double[] TWO_TAG_BOTPOSE = {
    3.0,
    4.0,
    0.0,
    0.0,
    0.0,
    90.0,
    LATENCY_MS,
    2,
    0.4,
    2.5,
    0.1,
    25,
    0.0,
    0.0,
    0.1,
    2.4,
    2.5,
    FIRST_TAG_AMBIGUITY,
    26,
    0.0,
    0.0,
    0.1,
    2.6,
    2.7,
    0.3
  };

  @Test
  void readsThePoseAndTagData() {
    PoseObservation observation =
        LimelightBotpose.toObservation(sample(TWO_TAG_BOTPOSE), PoseObservationType.MEGATAG_1);
    assertEquals(3.0, observation.pose().getX(), EPSILON);
    assertEquals(4.0, observation.pose().getY(), EPSILON);
    assertEquals(90.0, observation.pose().getRotation().toRotation2d().getDegrees(), EPSILON);
    assertEquals(2, observation.tagCount());
    assertEquals(2.5, observation.averageTagDistanceMeters(), EPSILON);
    assertEquals(FIRST_TAG_AMBIGUITY, observation.ambiguity(), EPSILON);
  }

  @Test
  void timestampIsWhenTheImageWasTaken() {
    PoseObservation observation =
        LimelightBotpose.toObservation(sample(TWO_TAG_BOTPOSE), PoseObservationType.MEGATAG_1);
    assertEquals(10.0 - 0.030, observation.timestampSeconds(), EPSILON);
  }

  @Test
  void megaTag2IsNeverAmbiguous() {
    PoseObservation observation =
        LimelightBotpose.toObservation(sample(TWO_TAG_BOTPOSE), PoseObservationType.MEGATAG_2);
    assertEquals(0.0, observation.ambiguity(), EPSILON);
  }

  @Test
  void listsEveryTagId() {
    assertEquals(List.of(25, 26), LimelightBotpose.tagIds(TWO_TAG_BOTPOSE));
  }

  @Test
  void anEmptyArrayHasNoPose() {
    assertFalse(LimelightBotpose.hasPose(new double[] {}));
    assertTrue(LimelightBotpose.hasPose(TWO_TAG_BOTPOSE));
  }

  @Test
  void sendsOnlyTheYaw() {
    assertArrayEquals(
        new double[] {45.0, 0.0, 0.0, 0.0, 0.0, 0.0},
        LimelightBotpose.orientation(Rotation2d.fromDegrees(45.0)),
        EPSILON);
  }

  private static TimestampedDoubleArray sample(double[] botpose) {
    return new TimestampedDoubleArray(PUBLISHED_MICROSECONDS, 0, botpose);
  }
}
