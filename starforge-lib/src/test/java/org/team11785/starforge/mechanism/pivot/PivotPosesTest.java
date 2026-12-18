package org.team11785.starforge.mechanism.pivot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.mount.FixedMount;

class PivotPosesTest {
  private static final double EPSILON = 1e-9;
  private static final double CLIMBER_X = -0.0508;
  private static final double CLIMBER_Y = 0.3429;
  private static final double CLIMBER_Z = 0.32;
  private static final double ARM_RADIANS = Math.toRadians(-77.0);
  private static final double ROLL_OFFSET = Math.toRadians(-35.0);
  private static final double SAME_DIRECTION = 1.0;
  private static final double CAD_INVERTED = -1.0;
  private static final double NO_OFFSET = 0.0;

  private final FixedMount climberMount =
      new FixedMount(new Pose3d(CLIMBER_X, CLIMBER_Y, CLIMBER_Z, Rotation3d.kZero));

  @Test
  void climberTurnsAboutTheRobotXAxis() {
    PivotPoses poses =
        new PivotPoses(
            climberMount,
            new PivotVisualization(
                Transform3d.kZero, ComponentAxis.ROLL, SAME_DIRECTION, ROLL_OFFSET));
    poses.update(ARM_RADIANS);

    Pose3d pose = poses.pose();
    assertEquals(CLIMBER_Y, pose.getY(), EPSILON);
    assertEquals(ARM_RADIANS + ROLL_OFFSET, pose.getRotation().getX(), EPSILON);
    assertEquals(0.0, pose.getRotation().getY(), EPSILON);
    assertEquals(0.0, pose.getRotation().getZ(), EPSILON);
  }

  @Test
  void pitchStaysTheDefaultForOldConfigs() {
    PivotPoses poses =
        new PivotPoses(
            climberMount, new PivotVisualization(Transform3d.kZero, CAD_INVERTED, NO_OFFSET));
    poses.update(ARM_RADIANS);

    assertEquals(-ARM_RADIANS, poses.pose().getRotation().getY(), EPSILON);
  }

  @Test
  void standingStillBuildsNoNewPose() {
    PivotPoses poses =
        new PivotPoses(
            climberMount, new PivotVisualization(Transform3d.kZero, SAME_DIRECTION, NO_OFFSET));
    poses.update(ARM_RADIANS);
    Pose3d first = poses.pose();
    poses.update(ARM_RADIANS);

    assertSame(first, poses.pose());
  }
}
