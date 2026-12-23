package org.team11785.starforge.vision.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.FakeVisionClock;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.io.VisionIOInputs;
import org.wpilib.fields.FieldTag;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;

class VisionIOTagSimTest {
  private static final long SEED = 11785L;
  private static final double NOW_SECONDS = 5.0;
  private static final double TAG_HEIGHT_METERS = 0.3;
  private static final double AVERAGE_TOLERANCE_METERS = 0.02;
  private static final double ONE_FRAME_TOLERANCE_METERS = 0.5;
  private static final double LATENCY_SECONDS = SimCameraSpec.limelightLike().latencySeconds();
  private static final int FRAMES = 200;
  private static final double EPSILON = 1e-9;

  /** Tag 1 at x = 4 faces −x (toward a robot at x = 1); tag 2 at x = 0 faces +x. */
  private static final List<FieldTag> TAGS =
      List.of(
          new FieldTag(1, new Pose3d(4.0, 2.0, TAG_HEIGHT_METERS, new Rotation3d(0, 0, Math.PI))),
          new FieldTag(2, new Pose3d(0.0, 2.0, TAG_HEIGHT_METERS, Rotation3d.ZERO)));

  private final FakeVisionClock clock = new FakeVisionClock(NOW_SECONDS);
  private final VisionIOInputs inputs = new VisionIOInputs();

  @Test
  void seesOnlyTheTagInFrontAndFacingIt() {
    receiveFrame(camera(new Pose2d(1.0, 2.0, Rotation2d.ZERO)));

    assertEquals(1, inputs.tagIds.length);
    assertEquals(1, inputs.tagIds[0]);
    PoseObservation observation = inputs.poseObservations[0];
    assertEquals(1, observation.tagCount());
    assertEquals(NOW_SECONDS, observation.timestampSeconds(), EPSILON);
  }

  @Test
  void noisyPosesAverageToTheTruePose() {
    VisionIOTagSim camera = camera(new Pose2d(1.0, 2.0, Rotation2d.ZERO));
    double sumX = 0.0;
    double sumY = 0.0;
    for (int i = 0; i < FRAMES; i++) {
      receiveFrame(camera);
      sumX += inputs.poseObservations[0].pose().getX();
      sumY += inputs.poseObservations[0].pose().getY();
    }
    assertEquals(1.0, sumX / FRAMES, AVERAGE_TOLERANCE_METERS);
    assertEquals(2.0, sumY / FRAMES, AVERAGE_TOLERANCE_METERS);
  }

  @Test
  void facingAwaySeesTheOtherTag() {
    receiveFrame(camera(new Pose2d(1.0, 2.0, Rotation2d.PI)));

    assertEquals(1, inputs.tagIds.length);
    assertEquals(2, inputs.tagIds[0]);
  }

  @Test
  void seesNothingFacingSideways() {
    receiveFrame(camera(new Pose2d(1.0, 2.0, Rotation2d.CCW_PI_2)));

    assertEquals(0, inputs.poseObservations.length);
    assertTrue(inputs.connected);
  }

  @Test
  void aFrameIsNotThereUntilItsLatencyHasPassed() {
    camera(new Pose2d(1.0, 2.0, Rotation2d.ZERO)).updateInputs(inputs);

    assertEquals(0, inputs.poseObservations.length);
  }

  @Test
  void aFrameShowsWhereTheRobotWasWhenItWasTaken() {
    MovableRobotPose robot = new MovableRobotPose(new Pose2d(1.0, 2.0, Rotation2d.ZERO));
    VisionIOTagSim camera = camera(robot);
    camera.updateInputs(inputs);
    robot.pose = new Pose2d(3.0, 2.0, Rotation2d.ZERO);
    clock.set(NOW_SECONDS + LATENCY_SECONDS);
    camera.updateInputs(inputs);

    assertEquals(NOW_SECONDS, inputs.poseObservations[0].timestampSeconds(), EPSILON);
    assertEquals(1.0, inputs.poseObservations[0].pose().getX(), ONE_FRAME_TOLERANCE_METERS);
  }

  /** Takes a picture and waits for it; the picture taken on arrival stays in flight. */
  private void receiveFrame(VisionIOTagSim camera) {
    camera.updateInputs(inputs);
    clock.set(clock.nowSeconds() + LATENCY_SECONDS);
    camera.updateInputs(inputs);
  }

  private VisionIOTagSim camera(Pose2d truePose) {
    return camera(new MovableRobotPose(truePose));
  }

  private VisionIOTagSim camera(MovableRobotPose robot) {
    return new VisionIOTagSim(
        robot, Transform3d.ZERO, TAGS, SimCameraSpec.limelightLike(), clock, new Random(SEED));
  }
}
