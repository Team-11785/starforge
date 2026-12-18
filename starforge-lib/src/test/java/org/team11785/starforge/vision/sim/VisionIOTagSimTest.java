package org.team11785.starforge.vision.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.apriltag.AprilTag;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.FakeVisionClock;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.io.VisionIOInputs;

class VisionIOTagSimTest {
  private static final long SEED = 11785L;
  private static final double NOW_SECONDS = 5.0;
  private static final double TAG_HEIGHT_METERS = 0.3;
  private static final double AVERAGE_TOLERANCE_METERS = 0.02;
  private static final int FRAMES = 200;
  private static final double EPSILON = 1e-9;

  /** Tag 1 at x = 4 faces −x (toward a robot at x = 1); tag 2 at x = 0 faces +x. */
  private static final List<AprilTag> TAGS =
      List.of(
          new AprilTag(1, new Pose3d(4.0, 2.0, TAG_HEIGHT_METERS, new Rotation3d(0, 0, Math.PI))),
          new AprilTag(2, new Pose3d(0.0, 2.0, TAG_HEIGHT_METERS, Rotation3d.kZero)));

  private final FakeVisionClock clock = new FakeVisionClock(NOW_SECONDS);
  private final VisionIOInputs inputs = new VisionIOInputs();

  @Test
  void seesOnlyTheTagInFrontAndFacingIt() {
    camera(new Pose2d(1.0, 2.0, Rotation2d.kZero)).updateInputs(inputs);

    assertEquals(1, inputs.tagIds.length);
    assertEquals(1, inputs.tagIds[0]);
    PoseObservation observation = inputs.poseObservations[0];
    assertEquals(1, observation.tagCount());
    assertEquals(
        NOW_SECONDS - SimCameraSpec.limelightLike().latencySeconds(),
        observation.timestampSeconds(),
        EPSILON);
  }

  @Test
  void noisyPosesAverageToTheTruePose() {
    VisionIOTagSim camera = camera(new Pose2d(1.0, 2.0, Rotation2d.kZero));
    double sumX = 0.0;
    double sumY = 0.0;
    for (int i = 0; i < FRAMES; i++) {
      camera.updateInputs(inputs);
      sumX += inputs.poseObservations[0].pose().getX();
      sumY += inputs.poseObservations[0].pose().getY();
    }
    assertEquals(1.0, sumX / FRAMES, AVERAGE_TOLERANCE_METERS);
    assertEquals(2.0, sumY / FRAMES, AVERAGE_TOLERANCE_METERS);
  }

  @Test
  void facingAwaySeesTheOtherTag() {
    camera(new Pose2d(1.0, 2.0, Rotation2d.kPi)).updateInputs(inputs);

    assertEquals(1, inputs.tagIds.length);
    assertEquals(2, inputs.tagIds[0]);
  }

  @Test
  void seesNothingFacingSideways() {
    camera(new Pose2d(1.0, 2.0, Rotation2d.kCCW_Pi_2)).updateInputs(inputs);

    assertEquals(0, inputs.poseObservations.length);
    assertTrue(inputs.connected);
  }

  private VisionIOTagSim camera(Pose2d truePose) {
    return new VisionIOTagSim(
        new FixedRobotPose(truePose),
        Transform3d.kZero,
        TAGS,
        SimCameraSpec.limelightLike(),
        clock,
        new Random(SEED));
  }
}
