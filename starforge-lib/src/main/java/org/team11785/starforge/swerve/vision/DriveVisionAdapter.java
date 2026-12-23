package org.team11785.starforge.swerve.vision;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.vision.RobotYawSource;
import org.team11785.starforge.vision.VisionMeasurementSink;
import org.team11785.starforge.vision.YawRateSource;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/**
 * Connects vision to the drive without either knowing the other: vision poses go into the drive's
 * pose estimate, and the drive's heading and turn rate go to the cameras and rejection rules.
 */
public class DriveVisionAdapter implements VisionMeasurementSink, RobotYawSource, YawRateSource {
  private final Drive drive;

  public DriveVisionAdapter(Drive drive) {
    this.drive = drive;
  }

  @Override
  public void addVisionMeasurement(
      Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> stdDevs) {
    drive.addVisionMeasurement(visionPose, timestampSeconds, stdDevs);
  }

  @Override
  public Rotation2d robotYaw() {
    return drive.getRotation();
  }

  @Override
  public double yawRateRadPerSec() {
    return drive.getChassisSpeeds().omega;
  }
}
