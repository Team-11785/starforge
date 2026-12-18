package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.junit.jupiter.api.Test;

class DriveToPoseControllerTest {
  private static final double DT_SECONDS = 0.02;
  private static final double PLANT_LAG_SECONDS = 0.05;
  private static final double PLANT_MAX_ACCELERATION = 8.0;
  private static final double MAX_SECONDS = 4.0;
  private static final double MAX_OVERSHOOT_METERS = 0.03;
  private static final double FIRST_STEP_SPEED_TOLERANCE = 0.15;
  private static final Pose2d START = new Pose2d(2.0, 2.0, Rotation2d.kZero);
  private static final Pose2d GOAL = new Pose2d(5.0, 4.0, Rotation2d.fromDegrees(120.0));

  private final DriveToPoseController controller =
      new DriveToPoseController(
          AlignGains.defaults(),
          AlignTolerance.defaults(),
          new FixedAlignConstraints(AlignConstraints.fast()));

  @Test
  void convergesWithinToleranceAndTimeWithoutOvershoot() {
    ClosedLoopRun run = runFrom(START, new ChassisSpeeds());

    assertTrue(run.atGoal, "not at goal after " + MAX_SECONDS + " s");
    assertTrue(run.seconds < MAX_SECONDS);
    assertTrue(
        run.finalPose.getTranslation().getDistance(GOAL.getTranslation())
            <= AlignTolerance.defaults().translationMeters());
    assertTrue(
        Math.abs(run.finalPose.getRotation().minus(GOAL.getRotation()).getRadians())
            <= AlignTolerance.defaults().rotationRadians());
    assertTrue(run.overshootMeters <= MAX_OVERSHOOT_METERS, "overshoot " + run.overshootMeters);
  }

  @Test
  void picksUpTheDriversSpeedWithoutAJerk() {
    ChassisSpeeds driverSpeed = new ChassisSpeeds(2.0, 0.0, 0.0);
    controller.reset(START, driverSpeed, GOAL);
    Pose2d oneLoopLater =
        new Pose2d(
            START.getX() + driverSpeed.vxMetersPerSecond * DT_SECONDS,
            START.getY() + driverSpeed.vyMetersPerSecond * DT_SECONDS,
            START.getRotation());

    ChassisSpeeds first = controller.calculate(oneLoopLater, DT_SECONDS);

    double towardGoal = speedToward(first, START, GOAL);
    double driverTowardGoal = speedToward(driverSpeed, START, GOAL);
    assertEquals(driverTowardGoal, towardGoal, FIRST_STEP_SPEED_TOLERANCE);
  }

  @Test
  void convergesWhenStartingAtSpeed() {
    ClosedLoopRun run = runFrom(START, new ChassisSpeeds(2.5, -1.0, 1.0));

    assertTrue(run.atGoal);
    assertTrue(run.overshootMeters <= MAX_OVERSHOOT_METERS, "overshoot " + run.overshootMeters);
  }

  @Test
  void turnsTheShortWayAcrossPi() {
    Pose2d start = new Pose2d(1.0, 1.0, Rotation2d.fromDegrees(170.0));
    Pose2d goal = new Pose2d(1.0, 1.0, Rotation2d.fromDegrees(-170.0));
    controller.reset(start, new ChassisSpeeds(), goal);

    ChassisSpeeds first = controller.calculate(start, DT_SECONDS);

    assertTrue(first.omegaRadiansPerSecond > 0.0);
    assertEquals(Math.toRadians(20.0), controller.headingErrorRadians(), 1e-9);
  }

  @Test
  void respectsTheSpeedLimit() {
    AlignConstraints slow = AlignConstraints.slow();
    DriveToPoseController slowController =
        new DriveToPoseController(
            AlignGains.defaults(), AlignTolerance.defaults(), new FixedAlignConstraints(slow));
    HolonomicPlant plant =
        new HolonomicPlant(START, new ChassisSpeeds(), PLANT_LAG_SECONDS, PLANT_MAX_ACCELERATION);
    slowController.reset(START, new ChassisSpeeds(), GOAL);
    double fastest = 0.0;
    for (int i = 0; i < 100; i++) {
      ChassisSpeeds command = slowController.calculate(plant.pose(), DT_SECONDS);
      fastest = Math.max(fastest, Math.hypot(command.vxMetersPerSecond, command.vyMetersPerSecond));
      plant.step(command, DT_SECONDS);
    }
    assertTrue(fastest <= slow.maxLinearVelocityMetersPerSec() * 1.1, "fastest " + fastest);
  }

  private ClosedLoopRun runFrom(Pose2d start, ChassisSpeeds startSpeed) {
    HolonomicPlant plant =
        new HolonomicPlant(start, startSpeed, PLANT_LAG_SECONDS, PLANT_MAX_ACCELERATION);
    controller.reset(start, startSpeed, GOAL);
    double approachX = GOAL.getX() - start.getX();
    double approachY = GOAL.getY() - start.getY();
    double approachLength = Math.hypot(approachX, approachY);
    ClosedLoopRun run = new ClosedLoopRun();
    while (run.seconds < MAX_SECONDS && !controller.atGoal()) {
      plant.step(controller.calculate(plant.pose(), DT_SECONDS), DT_SECONDS);
      run.seconds += DT_SECONDS;
      Pose2d pose = plant.pose();
      double past =
          ((pose.getX() - GOAL.getX()) * approachX + (pose.getY() - GOAL.getY()) * approachY)
              / approachLength;
      run.overshootMeters = Math.max(run.overshootMeters, past);
    }
    run.atGoal = controller.atGoal();
    run.finalPose = plant.pose();
    return run;
  }

  private static double speedToward(ChassisSpeeds speeds, Pose2d from, Pose2d to) {
    double dx = to.getX() - from.getX();
    double dy = to.getY() - from.getY();
    double length = Math.hypot(dx, dy);
    return (speeds.vxMetersPerSecond * dx + speeds.vyMetersPerSecond * dy) / length;
  }

  @Test
  void headingErrorIsWrapped() {
    controller.reset(START, new ChassisSpeeds(), GOAL);
    controller.calculate(START, DT_SECONDS);

    assertEquals(
        MathUtil.angleModulus(GOAL.getRotation().getRadians()),
        controller.headingErrorRadians(),
        1e-9);
  }
}
