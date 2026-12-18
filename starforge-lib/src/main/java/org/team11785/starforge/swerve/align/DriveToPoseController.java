package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.trajectory.TrapezoidProfile;

/**
 * Holonomic drive to a pose. Translation follows a {@link DistanceProfile} along the line to the
 * goal with a P loop on the distance; heading follows a {@link HeadingProfile}. Both start from the
 * robot's current speed, so taking over from the driver does not jerk. Plain math: no robot needed.
 */
public class DriveToPoseController {
  private final AlignGains gains;
  private final AlignTolerance tolerance;
  private final AlignConstraintsSource constraintsSource;
  private final DistanceProfile distanceProfile = new DistanceProfile();
  private final HeadingProfile headingProfile;
  private final GoalDebouncer debouncer;
  private final ChassisSpeeds fieldSpeeds = new ChassisSpeeds();
  private Pose2d goal = Pose2d.kZero;
  private double distanceErrorMeters = 0.0;
  private double headingErrorRadians = 0.0;
  private boolean atGoal = false;

  public DriveToPoseController(
      AlignGains gains, AlignTolerance tolerance, AlignConstraintsSource constraintsSource) {
    this.gains = gains;
    this.tolerance = tolerance;
    this.constraintsSource = constraintsSource;
    headingProfile = new HeadingProfile(gains.rotationKp());
    debouncer = new GoalDebouncer(tolerance.debounceSeconds());
  }

  /**
   * @param fieldVelocity the robot's measured field-relative speeds, picked up by the profiles
   */
  public void reset(Pose2d robot, ChassisSpeeds fieldVelocity, Pose2d newGoal) {
    goal = newGoal;
    AlignConstraints limits = constraintsSource.constraints();
    updateErrors(robot);
    distanceProfile.reset(distanceErrorMeters, speedTowardGoal(robot, fieldVelocity), limits);
    headingProfile.reset(
        robot.getRotation().getRadians(), fieldVelocity.omegaRadiansPerSecond, limits);
    debouncer.reset();
    atGoal = false;
  }

  /**
   * @return field-relative speeds to command; the same object every call
   */
  public ChassisSpeeds calculate(Pose2d robot, double dtSeconds) {
    AlignConstraints limits = constraintsSource.constraints();
    updateErrors(robot);
    fillTranslation(robot, distanceSpeed(dtSeconds, limits));
    fieldSpeeds.omegaRadiansPerSecond =
        headingProfile.step(
            dtSeconds, robot.getRotation().getRadians(), goal.getRotation().getRadians(), limits);
    atGoal =
        debouncer.update(tolerance.isWithin(distanceErrorMeters, headingErrorRadians), dtSeconds);
    return fieldSpeeds;
  }

  public boolean atGoal() {
    return atGoal;
  }

  public Pose2d goal() {
    return goal;
  }

  public double distanceErrorMeters() {
    return distanceErrorMeters;
  }

  /** Goal heading minus robot heading, wrapped to ±π. */
  public double headingErrorRadians() {
    return headingErrorRadians;
  }

  public TrapezoidProfile.State distanceSetpoint() {
    return distanceProfile.setpoint();
  }

  public TrapezoidProfile.State headingSetpoint() {
    return headingProfile.setpoint();
  }

  private void updateErrors(Pose2d robot) {
    distanceErrorMeters = robot.getTranslation().getDistance(goal.getTranslation());
    headingErrorRadians =
        MathUtil.angleModulus(goal.getRotation().getRadians() - robot.getRotation().getRadians());
  }

  /** Rate of change of the distance to the goal; negative means closing in. */
  private double distanceSpeed(double dtSeconds, AlignConstraints limits) {
    TrapezoidProfile.State setpoint = distanceProfile.step(dtSeconds, limits);
    double feedforward = setpoint.velocity * gains.feedforwardScale(distanceErrorMeters);
    double feedback = gains.translationKp() * (setpoint.position - distanceErrorMeters);
    return feedforward + feedback;
  }

  /** Moves along the line from the goal to the robot; a negative rate moves toward the goal. */
  private void fillTranslation(Pose2d robot, double distanceRate) {
    if (distanceErrorMeters == 0.0) {
      fieldSpeeds.vxMetersPerSecond = 0.0;
      fieldSpeeds.vyMetersPerSecond = 0.0;
      return;
    }
    double awayX = (robot.getX() - goal.getX()) / distanceErrorMeters;
    double awayY = (robot.getY() - goal.getY()) / distanceErrorMeters;
    fieldSpeeds.vxMetersPerSecond = awayX * distanceRate;
    fieldSpeeds.vyMetersPerSecond = awayY * distanceRate;
  }

  private double speedTowardGoal(Pose2d robot, ChassisSpeeds fieldVelocity) {
    if (distanceErrorMeters == 0.0) {
      return 0.0;
    }
    double towardX = (goal.getX() - robot.getX()) / distanceErrorMeters;
    double towardY = (goal.getY() - robot.getY()) / distanceErrorMeters;
    return fieldVelocity.vxMetersPerSecond * towardX + fieldVelocity.vyMetersPerSecond * towardY;
  }
}
