package org.team11785.starforge.swerve.odometry;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/** A pose estimator {@link EstimatorTrial} can drive. */
interface EstimatorUnderTest {
  void sample(double seconds, Rotation2d gyro, SwerveModulePosition[] positions);

  void vision(Pose2d pose, double seconds, Matrix<N3, N1> stdDevs);

  Pose2d pose();
}
