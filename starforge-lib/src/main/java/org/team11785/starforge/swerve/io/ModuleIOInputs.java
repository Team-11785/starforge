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
  /**
   * Drive motor output volts. Sim ({@code ModuleIOSim}): the time-weighted average over the loop's
   * physics sub-ticks. Real ({@code ModuleIOTalonFX}/{@code TalonFXS}): Phoenix {@code
   * MotorVoltage}, one sample from the latest status frame at the control signal rate, not an
   * average. The Talon's 1 kHz loop can move the output between frames, so a real log's value is
   * noisier than the sim's and lags the loop by up to one frame.
   */
  public double driveAppliedVolts = 0.0;

  public double driveCurrentAmps = 0.0;
  public double driveTempCelsius = 0.0;

  public boolean turnConnected = false;
  public boolean turnEncoderConnected = false;
  public Rotation2d turnAbsolutePosition = Rotation2d.kZero;
  public Rotation2d turnPosition = Rotation2d.kZero;
  public double turnVelocityRadPerSec = 0.0;
  /**
   * Steer motor output volts, averaged in sim and sampled on the real robot exactly as {@link
   * #driveAppliedVolts}. The sim steer loop changes its output on every 1 kHz sub-tick, so only the
   * average explains the motion logged over the loop.
   */
  public double turnAppliedVolts = 0.0;

  public double turnCurrentAmps = 0.0;
  public double turnTempCelsius = 0.0;

  public double[] odometryTimestamps = new double[] {};
  public double[] odometryDrivePositionsRad = new double[] {};
  public Rotation2d[] odometryTurnPositions = new Rotation2d[] {};
}
