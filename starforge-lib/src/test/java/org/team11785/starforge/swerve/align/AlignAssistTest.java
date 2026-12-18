package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.junit.jupiter.api.Test;

class AlignAssistTest {
  private static final double DT_SECONDS = 0.02;
  private static final double LANE_KP = 2.0;
  private static final double MAX_CORRECTION = 1.0;
  private static final double EPSILON = 1e-9;

  @Test
  void aimAtPointFacesTheTarget() {
    AimAtPoint aim = new AimAtPoint(new Translation2d(5.0, 5.0), Rotation2d.kZero);

    assertEquals(Math.PI / 4, aim.headingRadians(new Pose2d(4.0, 4.0, Rotation2d.kZero)), EPSILON);
  }

  @Test
  void aimAtPointCanFaceWithTheBack() {
    AimAtPoint aim = new AimAtPoint(new Translation2d(5.0, 4.0), Rotation2d.kPi);

    assertEquals(Math.PI, aim.headingRadians(new Pose2d(4.0, 4.0, Rotation2d.kZero)), EPSILON);
  }

  @Test
  void laneSnapKeepsAlongSpeedAndPullsOntoTheLane() {
    LaneSnap lane =
        new LaneSnap(new Translation2d(0.0, 2.0), Rotation2d.kZero, LANE_KP, MAX_CORRECTION);
    ChassisSpeeds speeds = new ChassisSpeeds(1.5, 0.8, 0.0);

    lane.adjust(new Pose2d(3.0, 2.25, Rotation2d.kZero), speeds);

    assertEquals(1.5, speeds.vxMetersPerSecond, EPSILON);
    assertEquals(-LANE_KP * 0.25, speeds.vyMetersPerSecond, EPSILON);
  }

  @Test
  void laneSnapCapsTheCorrection() {
    LaneSnap lane =
        new LaneSnap(new Translation2d(0.0, 2.0), Rotation2d.kZero, LANE_KP, MAX_CORRECTION);
    ChassisSpeeds speeds = new ChassisSpeeds();

    lane.adjust(new Pose2d(3.0, -3.0, Rotation2d.kZero), speeds);

    assertEquals(MAX_CORRECTION, speeds.vyMetersPerSecond, EPSILON);
  }

  @Test
  void laneSnapWorksOnADiagonalLane() {
    LaneSnap lane =
        new LaneSnap(Translation2d.kZero, Rotation2d.fromDegrees(45.0), LANE_KP, MAX_CORRECTION);

    assertEquals(
        Math.sqrt(2.0) / 2.0, lane.offsetFromLane(new Pose2d(0.0, 1.0, Rotation2d.kZero)), EPSILON);
  }

  @Test
  void assistTurnsTowardTheTargetAndPassesTranslation() {
    AlignAssistController assist =
        new AlignAssistController(
            new FixedHeading(Rotation2d.kCCW_Pi_2),
            new DriverTranslation(),
            AlignGains.defaults(),
            new FixedAlignConstraints(AlignConstraints.fast()));
    Pose2d robot = new Pose2d(1.0, 1.0, Rotation2d.kZero);
    assist.reset(robot, 0.0);

    ChassisSpeeds speeds = assist.calculate(robot, 1.0, -0.5, DT_SECONDS);

    assertEquals(1.0, speeds.vxMetersPerSecond, EPSILON);
    assertEquals(-0.5, speeds.vyMetersPerSecond, EPSILON);
    assertTrue(speeds.omegaRadiansPerSecond > 0.0);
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
    ChassisSpeeds field = new ChassisSpeeds(1.0, 2.0, 0.5);
    ChassisSpeeds robot = new ChassisSpeeds();
    ChassisSpeeds back = new ChassisSpeeds();
    Rotation2d heading = Rotation2d.fromDegrees(37.0);

    ChassisSpeedsFrames.toRobotRelative(field, heading, robot);
    ChassisSpeedsFrames.toFieldRelative(robot, heading, back);

    assertEquals(field.vxMetersPerSecond, back.vxMetersPerSecond, EPSILON);
    assertEquals(field.vyMetersPerSecond, back.vyMetersPerSecond, EPSILON);
    assertEquals(
        ChassisSpeeds.fromFieldRelativeSpeeds(field, heading).vxMetersPerSecond,
        robot.vxMetersPerSecond,
        EPSILON);
  }
}
