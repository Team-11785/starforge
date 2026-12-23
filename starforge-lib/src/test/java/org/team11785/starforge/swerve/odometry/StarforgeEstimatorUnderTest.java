package org.team11785.starforge.swerve.odometry;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/** {@link SwerveOdometry} with a gyro the trial writes. */
class StarforgeEstimatorUnderTest implements EstimatorUnderTest {
  private final SwerveOdometry odometry;
  private final SettableHeading gyro = new SettableHeading();

  StarforgeEstimatorUnderTest(SwerveDriveKinematics kinematics, SwerveModulePosition[] start) {
    odometry = new SwerveOdometry(kinematics, gyro);
    odometry.resetPose(Pose2d.ZERO, start);
  }

  @Override
  public void sample(double seconds, Rotation2d newGyro, SwerveModulePosition[] positions) {
    gyro.heading = newGyro;
    odometry.addSample(seconds, 0, positions);
  }

  @Override
  public void vision(Pose2d pose, double seconds, Matrix<N3, N1> stdDevs) {
    odometry.addVisionMeasurement(pose, seconds, stdDevs);
  }

  @Override
  public Pose2d pose() {
    return odometry.getPose();
  }
}
