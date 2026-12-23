package org.team11785.starforge.swerve.align;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.util.MathUtil;

/**
 * The driver drives, the robot turns: translation comes from the driver through a {@link
 * TranslationAssist} (for example {@link LaneSnap}), heading follows a {@link HeadingTarget}
 * through a {@link HeadingProfile}. Plain math: no robot needed.
 */
public class AlignAssistController {
  private final HeadingTarget headingTarget;
  private final TranslationAssist translationAssist;
  private final AlignConstraintsSource constraintsSource;
  private final HeadingProfile headingProfile;
  private final ChassisVelocities fieldSpeeds = new ChassisVelocities();
  private double headingErrorRadians = 0.0;

  public AlignAssistController(
      HeadingTarget headingTarget,
      TranslationAssist translationAssist,
      AlignGains gains,
      AlignConstraintsSource constraintsSource) {
    this.headingTarget = headingTarget;
    this.translationAssist = translationAssist;
    this.constraintsSource = constraintsSource;
    headingProfile = new HeadingProfile(gains.rotationKp());
  }

  public void reset(Pose2d robot, double turnRateRadPerSec) {
    headingProfile.reset(
        robot.getRotation().getRadians(), turnRateRadPerSec, constraintsSource.constraints());
  }

  /**
   * @return field-relative speeds to command; the same object every call
   */
  public ChassisVelocities calculate(
      Pose2d robot, double driverVxMetersPerSec, double driverVyMetersPerSec, double dtSeconds) {
    fieldSpeeds.vx = driverVxMetersPerSec;
    fieldSpeeds.vy = driverVyMetersPerSec;
    translationAssist.adjust(robot, fieldSpeeds);
    double goalRadians = headingTarget.headingRadians(robot);
    double headingRadians = robot.getRotation().getRadians();
    headingErrorRadians = MathUtil.angleModulus(goalRadians - headingRadians);
    fieldSpeeds.omega =
        headingProfile.step(
            dtSeconds,
            headingRadians,
            goalRadians,
            headingTarget.headingRateRadPerSec(robot),
            constraintsSource.constraints());
    return fieldSpeeds;
  }

  public double headingErrorRadians() {
    return headingErrorRadians;
  }
}
