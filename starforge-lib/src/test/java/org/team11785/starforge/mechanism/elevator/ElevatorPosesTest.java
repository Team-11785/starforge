package org.team11785.starforge.mechanism.elevator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Translation3d;
import org.junit.jupiter.api.Test;

class ElevatorPosesTest {
  private static final double EPSILON = 1e-9;
  private static final Translation3d MAST_ORIGIN = new Translation3d(0.0825, 0.0, 0.029);
  private static final double MAST_RADIANS = Math.toRadians(82.0);
  private static final double CARRIAGE_OFFSET = 0.235;
  private static final int ONE_STAGE = 1;
  private static final double TRAVEL = 1.0;
  private static final double HALF = 0.5;

  @Test
  void carriageAndStagesSlideAlongTheTiltedMast() {
    ElevatorPoses poses =
        new ElevatorPoses(
            new ElevatorVisualization(MAST_ORIGIN, CARRIAGE_OFFSET, new CascadeStages(ONE_STAGE)),
            MAST_RADIANS);
    poses.update(TRAVEL);

    assertAlongMast(TRAVEL + CARRIAGE_OFFSET, poses.carriagePose());
    assertAlongMast(TRAVEL * HALF, poses.stagePoses()[0]);
  }

  @Test
  void standingStillBuildsNoNewPoses() {
    ElevatorPoses poses =
        new ElevatorPoses(
            new ElevatorVisualization(MAST_ORIGIN, CARRIAGE_OFFSET, new CascadeStages(ONE_STAGE)),
            MAST_RADIANS);
    poses.update(TRAVEL);
    Pose3d carriage = poses.carriagePose();
    Pose3d stage = poses.stagePoses()[0];
    poses.update(TRAVEL);

    assertSame(carriage, poses.carriagePose());
    assertSame(stage, poses.stagePoses()[0]);
    poses.update(TRAVEL * HALF);
    assertNotSame(carriage, poses.carriagePose());
  }

  private static void assertAlongMast(double distance, Pose3d pose) {
    assertEquals(MAST_ORIGIN.getX() + distance * Math.cos(MAST_RADIANS), pose.getX(), EPSILON);
    assertEquals(MAST_ORIGIN.getY(), pose.getY(), EPSILON);
    assertEquals(MAST_ORIGIN.getZ() + distance * Math.sin(MAST_RADIANS), pose.getZ(), EPSILON);
  }
}
