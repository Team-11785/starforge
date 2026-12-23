package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class AlignAssistTest {
  private static final double DT_SECONDS = 0.02;
  private static final double LANE_KP = 2.0;
  private static final double MAX_CORRECTION = 1.0;
  private static final double EPSILON = 1e-9;

  @Test
  void aimAtPointFacesTheTarget() {
    AimAtPoint aim = new AimAtPoint(new Translation2d(5.0, 5.0), Rotation2d.ZERO);

    assertEquals(Math.PI / 4, aim.headingRadians(new Pose2d(4.0, 4.0, Rotation2d.ZERO)), EPSILON);
  }

  @Test
  void aimAtPointCanFaceWithTheBack() {
    AimAtPoint aim = new AimAtPoint(new Translation2d(5.0, 4.0), Rotation2d.PI);

    assertEquals(Math.PI, aim.headingRadians(new Pose2d(4.0, 4.0, Rotation2d.ZERO)), EPSILON);
  }

  @Test
  void laneSnapKeepsAlongSpeedAndPullsOntoTheLane() {
    LaneSnap lane =
        new LaneSnap(new Translation2d(0.0, 2.0), Rotation2d.ZERO, LANE_KP, MAX_CORRECTION);
    ChassisVelocities speeds = new ChassisVelocities(1.5, 0.8, 0.0);

    lane.adjust(new Pose2d(3.0, 2.25, Rotation2d.ZERO), speeds);

    assertEquals(1.5, speeds.vx, EPSILON);
    assertEquals(-LANE_KP * 0.25, speeds.vy, EPSILON);
  }

  @Test
  void laneSnapCapsTheCorrection() {
    LaneSnap lane =
        new LaneSnap(new Translation2d(0.0, 2.0), Rotation2d.ZERO, LANE_KP, MAX_CORRECTION);
    ChassisVelocities speeds = new ChassisVelocities();

    lane.adjust(new Pose2d(3.0, -3.0, Rotation2d.ZERO), speeds);

    assertEquals(MAX_CORRECTION, speeds.vy, EPSILON);
  }

  @Test
  void laneSnapWorksOnADiagonalLane() {
    LaneSnap lane =
        new LaneSnap(Translation2d.ZERO, Rotation2d.fromDegrees(45.0), LANE_KP, MAX_CORRECTION);

    assertEquals(
        Math.sqrt(2.0) / 2.0, lane.offsetFromLane(new Pose2d(0.0, 1.0, Rotation2d.ZERO)), EPSILON);
  }

  @Test
  void assistTurnsTowardTheTargetAndPassesTranslation() {
    AlignAssistController assist =
        new AlignAssistController(
            new FixedHeading(Rotation2d.CCW_PI_2),
            new DriverTranslation(),
            AlignGains.defaults(),
            new FixedAlignConstraints(AlignConstraints.fast()));
    Pose2d robot = new Pose2d(1.0, 1.0, Rotation2d.ZERO);
    assist.reset(robot, 0.0);

    ChassisVelocities speeds = assist.calculate(robot, 1.0, -0.5, DT_SECONDS);

    assertEquals(1.0, speeds.vx, EPSILON);
    assertEquals(-0.5, speeds.vy, EPSILON);
    assertTrue(speeds.omega > 0.0);
    assertEquals(Math.PI / 2, assist.headingErrorRadians(), EPSILON);
  }

  @Test
  void switchedConstraintsFollowTheCondition() {
    boolean[] slow = {true};
    SwitchedAlignConstraints constraints =
        new SwitchedAlignConstraints(
            new HeldFlag(slow), AlignConstraints.slow(), AlignConstraints.fast());

    assertEquals(AlignConstraints.slow(), constraints.constraints());
    slow[0] = false;
    assertEquals(AlignConstraints.fast(), constraints.constraints());
  }

  @Test
  void debouncerNeedsTheConditionToHold() {
    GoalDebouncer debouncer = new GoalDebouncer(0.1);

    for (int i = 0; i < 4; i++) {
      assertEquals(false, debouncer.update(true, DT_SECONDS));
    }
    assertEquals(false, debouncer.update(false, DT_SECONDS));
    for (int i = 0; i < 4; i++) {
      debouncer.update(true, DT_SECONDS);
    }
    assertTrue(debouncer.update(true, DT_SECONDS));
  }

  @Test
  void framesRoundTrip() {
    ChassisVelocities field = new ChassisVelocities(1.0, 2.0, 0.5);
    ChassisVelocities robot = new ChassisVelocities();
    ChassisVelocities back = new ChassisVelocities();
    Rotation2d heading = Rotation2d.fromDegrees(37.0);

    ChassisSpeedsFrames.toRobotRelative(field, heading, robot);
    ChassisSpeedsFrames.toFieldRelative(robot, heading, back);

    assertEquals(field.vx, back.vx, EPSILON);
    assertEquals(field.vy, back.vy, EPSILON);
    assertEquals(field.toRobotRelative(heading).vx, robot.vx, EPSILON);
  }
}
