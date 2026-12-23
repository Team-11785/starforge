package org.team11785.starforge.swerve.path;

import java.util.List;
import org.team11785.starforge.swerve.setpoint.WheelLimits;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.trajectory.DrivetrainSplineSample;
import org.wpilib.math.trajectory.DrivetrainSplineTrajectory;
import org.wpilib.math.trajectory.DrivetrainSplineTrajectoryGenerator;
import org.wpilib.math.trajectory.TrajectoryConfig;

/**
 * A {@link PathShape} with a time for every point. Building one takes milliseconds, so build it
 * with the auto and not while the robot is waiting to move. The robot turns the short way from its
 * starting heading to its final one, gently at both ends.
 */
public class DrivePath {
  private static final double PEAK_OF_SMOOTH_TURN = 6.0;

  private final PathShape shape;
  private final DrivetrainSplineTrajectory travel;
  private final double turnRadians;

  /**
   * @param limits leave room below the drive's own limits, for turning and for catching up
   */
  public DrivePath(PathShape shape, WheelLimits limits) {
    this.shape = shape;
    turnRadians = shape.end().getRotation().minus(shape.start().getRotation()).getRadians();
    travel =
        DrivetrainSplineTrajectoryGenerator.generate(
            shape.startOfTravel(), shape.through(), shape.endOfTravel(), config(limits));
  }

  public double durationSeconds() {
    return travel.duration();
  }

  public Pose2d end() {
    return shape.end();
  }

  /** Where to be, this long after the start. Past the end it is the end, standing still. */
  public PathSample at(double seconds) {
    double time = Math.min(Math.max(seconds, 0.0), durationSeconds());
    DrivetrainSplineSample sample = travel.sampleAt(time);
    Translation2d velocity = new Translation2d(sample.forwardVelocity(), sample.pose.getRotation());
    double done = time / durationSeconds();
    Pose2d pose = new Pose2d(sample.pose.getTranslation(), headingWhen(done));
    return new PathSample(
        pose, new ChassisVelocities(velocity.getX(), velocity.getY(), turnRateWhen(done)));
  }

  /** The points of the path, to draw on the field. */
  public Pose2d[] drawing() {
    List<DrivetrainSplineSample> samples = travel.getSamples();
    Pose2d[] poses = new Pose2d[samples.size()];
    for (int i = 0; i < poses.length; i++) {
      poses[i] = samples.get(i).pose;
    }
    return poses;
  }

  private Rotation2d headingWhen(double done) {
    double smooth = done * done * (3.0 - 2.0 * done);
    return shape.start().getRotation().plus(Rotation2d.fromRadians(turnRadians * smooth));
  }

  private double turnRateWhen(double done) {
    return PEAK_OF_SMOOTH_TURN * turnRadians * done * (1.0 - done) / durationSeconds();
  }

  private static TrajectoryConfig config(WheelLimits limits) {
    return new TrajectoryConfig(limits.topSpeedMetersPerSec(), limits.gripMetersPerSecSq())
        .addConstraint(new GripConstraint(limits));
  }
}
