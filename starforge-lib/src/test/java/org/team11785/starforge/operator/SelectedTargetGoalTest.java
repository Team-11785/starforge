package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.field.FakeAlliance;
import org.team11785.starforge.field.MirroredFieldSymmetry;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.sensor.NoInputsLog;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

class SelectedTargetGoalTest {
  private static final double EPSILON = 1e-9;
  private static final Pose2d ROBOT = new Pose2d(5.0, 5.0, Rotation2d.ZERO);

  private final ScriptedInputsIO io = new ScriptedInputsIO();
  private final OperatorSelection selection =
      new OperatorSelection(
          TestGrids.twoTargets(), io, new OperatorSelectionIOInputs(), new NoInputsLog());
  private final FakeAlliance alliance = new FakeAlliance(false);
  private final SelectedTargetGoal goal =
      new SelectedTargetGoal(selection, new MirroredFieldSymmetry(), alliance);

  @Test
  void holdsWhereTheRobotIsWithNothingSelected() {
    selection.refresh();

    assertSame(ROBOT, goal.goal(ROBOT));
  }

  @Test
  void blueDrivesToTheBluePose() {
    io.choose(TestGrids.HIGH, TestGrids.BOX);
    selection.refresh();

    assertSame(TestGrids.HIGH_POSE, goal.goal(ROBOT));
  }

  @Test
  void redDrivesToTheMirroredPose() {
    alliance.setRed(true);
    io.choose(TestGrids.HIGH, TestGrids.BOX);
    selection.refresh();

    Pose2d red = goal.goal(ROBOT);

    assertEquals(-TestGrids.HIGH_POSE.getX(), red.getX(), EPSILON);
    assertEquals(TestGrids.HIGH_POSE.getY(), red.getY(), EPSILON);
    assertEquals(0.0, red.getRotation().getRadians(), EPSILON);
  }
}
