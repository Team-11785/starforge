package org.team11785.starforge.mechanism.visualization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation3d;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.elevator.ContinuousStages;
import org.team11785.starforge.mechanism.elevator.ElevatorPoses;
import org.team11785.starforge.mechanism.elevator.ElevatorVisualization;
import org.team11785.starforge.mechanism.elevator.StagePickup;
import org.team11785.starforge.mechanism.mount.FixedMount;

class ComponentPoseLayoutTest {
  private static final double MAST_RADIANS = Math.toRadians(82.0);
  private static final double CARRIAGE_OFFSET = 0.24;
  private static final double FIRST_PICKUP_OFFSET = -0.6;
  private static final double SECOND_PICKUP_OFFSET = -0.66;
  private static final double RESTING = 0.0;
  private static final double TRAVEL = 1.5;
  private static final int MIDDLE_STAGE = 0;
  private static final int INNER_STAGE = 1;
  private static final int CARRIAGE = 2;
  private static final int CLIMBER = 3;
  private static final int CARRIAGE_DRIVEN_STAGE = 0;
  private static final int SECOND_PICKED_UP_STAGE = 1;
  private static final int COMPONENT_COUNT = 4;
  private static final double CLIMBER_X = -0.05;
  private static final double CLIMBER_Y = 0.34;
  private static final double CLIMBER_Z = 0.32;

  private final ElevatorPoses elevator =
      new ElevatorPoses(
          new ElevatorVisualization(
              Translation3d.kZero,
              CARRIAGE_OFFSET,
              new ContinuousStages(
                  new StagePickup(FIRST_PICKUP_OFFSET, RESTING),
                  new StagePickup(SECOND_PICKUP_OFFSET, RESTING))),
          MAST_RADIANS);
  private final FixedMount climber =
      new FixedMount(new Pose3d(CLIMBER_X, CLIMBER_Y, CLIMBER_Z, Rotation3d.kZero));

  @Test
  void fillsTheModelOrderFromRegisteredSources() {
    ComponentPoseLayout layout =
        new ComponentPoseLayout(
            new ElevatorStageComponent(elevator, SECOND_PICKED_UP_STAGE),
            new ElevatorStageComponent(elevator, CARRIAGE_DRIVEN_STAGE),
            new CarriagePoseSource(elevator),
            new MountComponent(climber));
    elevator.update(TRAVEL);
    layout.update();

    Pose3d[] poses = layout.poses();
    assertEquals(COMPONENT_COUNT, poses.length);
    assertSame(elevator.stagePoses()[SECOND_PICKED_UP_STAGE], poses[MIDDLE_STAGE]);
    assertSame(elevator.stagePoses()[CARRIAGE_DRIVEN_STAGE], poses[INNER_STAGE]);
    assertSame(elevator.carriagePose(), poses[CARRIAGE]);
    assertSame(climber.mountPose(), poses[CLIMBER]);
  }

  @Test
  void reusesItsArray() {
    ComponentPoseLayout layout = new ComponentPoseLayout(new MountComponent(climber));
    Pose3d[] first = layout.poses();
    layout.update();

    assertSame(first, layout.poses());
  }
}
