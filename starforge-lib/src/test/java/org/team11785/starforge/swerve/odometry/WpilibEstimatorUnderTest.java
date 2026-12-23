package org.team11785.starforge.swerve.odometry;

import org.wpilib.math.estimator.SwerveDrivePoseEstimator;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/** WPILib's estimator with its default trust, the one to beat. */
class WpilibEstimatorUnderTest implements EstimatorUnderTest {
  private final SwerveDrivePoseEstimator estimator;

  WpilibEstimatorUnderTest(SwerveDriveKinematics kinematics, SwerveModulePosition[] start) {
    estimator = new SwerveDrivePoseEstimator(kinematics, Rotation2d.ZERO, start, Pose2d.ZERO);
  }

  @Override
  public void sample(double seconds, Rotation2d gyro, SwerveModulePosition[] positions) {
    estimator.updateWithTime(seconds, gyro, positions);
  }

  @Override
  public void vision(Pose2d pose, double seconds, Matrix<N3, N1> stdDevs) {
    estimator.addVisionMeasurement(pose, seconds, stdDevs);
  }

  @Override
  public Pose2d pose() {
    return estimator.getEstimatedPosition();
  }
}
