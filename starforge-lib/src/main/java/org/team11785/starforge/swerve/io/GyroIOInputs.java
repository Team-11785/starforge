package org.team11785.starforge.swerve.io;

import edu.wpi.first.math.geometry.Rotation2d;
import org.littletonrobotics.junction.AutoLog;

/**
 * What a gyro reports each loop. A gyro without high-rate samples leaves the odometry arrays empty.
 */
@AutoLog
public class GyroIOInputs {
  public boolean connected = false;
  public Rotation2d yawPosition = Rotation2d.kZero;
  public double yawVelocityRadPerSec = 0.0;
  public double[] odometryYawTimestamps = new double[] {};
  public Rotation2d[] odometryYawPositions = new Rotation2d[] {};
}
