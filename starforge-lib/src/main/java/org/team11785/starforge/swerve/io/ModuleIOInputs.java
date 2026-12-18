package org.team11785.starforge.swerve.io;

import edu.wpi.first.math.geometry.Rotation2d;
import org.littletonrobotics.junction.AutoLog;

/**
 * What one swerve module's hardware reports each loop. The odometry arrays hold every high-rate
 * sample taken since the last loop, all sampled together.
 */
@AutoLog
public class ModuleIOInputs {
  public boolean driveConnected = false;
  public double drivePositionRad = 0.0;
  public double driveVelocityRadPerSec = 0.0;
  public double driveAppliedVolts = 0.0;
  public double driveCurrentAmps = 0.0;
  public double driveTempCelsius = 0.0;

  public boolean turnConnected = false;
  public boolean turnEncoderConnected = false;
  public Rotation2d turnAbsolutePosition = Rotation2d.kZero;
  public Rotation2d turnPosition = Rotation2d.kZero;
  public double turnVelocityRadPerSec = 0.0;
  public double turnAppliedVolts = 0.0;
  public double turnCurrentAmps = 0.0;
  public double turnTempCelsius = 0.0;

  public double[] odometryTimestamps = new double[] {};
  public double[] odometryDrivePositionsRad = new double[] {};
  public Rotation2d[] odometryTurnPositions = new Rotation2d[] {};
}
