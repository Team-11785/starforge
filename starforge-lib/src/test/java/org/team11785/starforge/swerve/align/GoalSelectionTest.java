package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.field.FakeAlliance;
import org.team11785.starforge.field.RotationalFieldSymmetry;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;

class GoalSelectionTest {
  private static final double EPSILON = 1e-9;
  private static final Pose2d FACE_A = new Pose2d(3.0, 4.0, Rotation2d.ZERO);
  private static final Pose2d FACE_B = new Pose2d(4.0, 3.0, Rotation2d.CCW_PI_2);
  private static final Pose2d FACE_C = new Pose2d(5.0, 4.0, Rotation2d.PI);
  private static final List<Pose2d> FACES = List.of(FACE_A, FACE_B, FACE_C);

  @Test
  void fixedGoalIgnoresTheRobot() {
    assertSame(FACE_A, new FixedGoal(FACE_A).goal(new Pose2d(9.0, 9.0, Rotation2d.ZERO)));
  }

  @Test
  void nearestPicksTheClosestFace() {
    NearestGoal nearest = new NearestGoal(FACES);

    assertSame(FACE_B, nearest.goal(new Pose2d(4.1, 1.0, Rotation2d.ZERO)));
    assertSame(FACE_C, nearest.goal(new Pose2d(7.0, 4.2, Rotation2d.ZERO)));
  }

  @Test
  void nearestBreaksTiesWithTheFirst() {
    assertSame(FACE_A, new NearestGoal(FACES).goal(new Pose2d(4.0, 4.0, Rotation2d.ZERO)));
  }

  @Test
  void nearestNeedsACandidate() {
    assertThrows(IllegalArgumentException.class, () -> new NearestGoal(List.of()));
  }

  @Test
  void blueAllianceUsesTheBlueGoal() {
    AllianceFlippedGoal goal = flipped(new FakeAlliance(false));

    assertSame(FACE_B, goal.goal(new Pose2d(4.1, 1.0, Rotation2d.ZERO)));
  }

  @Test
  void redAlliancePicksNearestInItsOwnHalfAndFlipsIt() {
    AllianceFlippedGoal goal = flipped(new FakeAlliance(true));
    Pose2d redRobotNearFlippedB = new Pose2d(-4.1, -1.0, Rotation2d.ZERO);

    Pose2d red = goal.goal(redRobotNearFlippedB);

    assertEquals(-FACE_B.getX(), red.getX(), EPSILON);
    assertEquals(-FACE_B.getY(), red.getY(), EPSILON);
    assertEquals(-90.0, red.getRotation().getDegrees(), EPSILON);
  }

  private static AllianceFlippedGoal flipped(FakeAlliance alliance) {
    return new AllianceFlippedGoal(new NearestGoal(FACES), new RotationalFieldSymmetry(), alliance);
  }
}
