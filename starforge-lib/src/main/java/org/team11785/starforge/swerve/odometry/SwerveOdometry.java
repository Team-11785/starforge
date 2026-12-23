package org.team11785.starforge.swerve.odometry;

import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.vision.VisionMeasurementSink;
import org.wpilib.math.estimator.SwerveDrivePoseEstimator;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Twist2d;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/**
 * Tracks where the robot is on the field from wheel samples and a heading source. Plain math with
 * no hardware, so it can be unit tested.
 */
public class SwerveOdometry implements VisionMeasurementSink {
  private final SwerveDriveKinematics kinematics;
  private final HeadingSource headingSource;
  private final SwerveDrivePoseEstimator poseEstimator;
  private SwerveModulePosition[] lastPositions;
  private Rotation2d rawHeading = Rotation2d.ZERO;

  public SwerveOdometry(SwerveDriveKinematics kinematics, HeadingSource headingSource) {
    this.kinematics = kinematics;
    this.headingSource = headingSource;
    this.lastPositions = zeroPositions(kinematics.getModules().length);
    this.poseEstimator =
        new SwerveDrivePoseEstimator(kinematics, rawHeading, lastPositions, Pose2d.ZERO);
  }

  /** Adds one odometry sample: every module's position at the same moment. */
  public void addSample(
      double timestampSeconds, int sampleIndex, SwerveModulePosition[] positions) {
    Twist2d wheelTwist = kinematics.toTwist2d(lastPositions, positions);
    lastPositions = positions;
    rawHeading = headingSource.headingAt(sampleIndex, wheelTwist);
    poseEstimator.updateWithTime(timestampSeconds, rawHeading, positions);
  }

  public Pose2d getPose() {
    return poseEstimator.getEstimatedPosition();
  }

  /** Moves the robot to a new pose. Re-zeroing the heading is a reset with a new rotation. */
  public void resetPose(Pose2d pose, SwerveModulePosition[] positions) {
    lastPositions = positions;
    poseEstimator.resetPosition(rawHeading, positions, pose);
  }

  @Override
  public void addVisionMeasurement(
      Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> standardDeviations) {
    poseEstimator.addVisionMeasurement(visionPose, timestampSeconds, standardDeviations);
  }

  private static SwerveModulePosition[] zeroPositions(int moduleCount) {
    SwerveModulePosition[] positions = new SwerveModulePosition[moduleCount];
    for (int i = 0; i < moduleCount; i++) {
      positions[i] = new SwerveModulePosition();
    }
    return positions;
  }
}
