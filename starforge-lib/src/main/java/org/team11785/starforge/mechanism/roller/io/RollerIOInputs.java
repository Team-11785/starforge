package org.team11785.starforge.mechanism.roller.io;

import org.littletonrobotics.junction.AutoLog;

/** What a roller's hardware reports each loop, at the output shaft. */
@AutoLog
public class RollerIOInputs {
  public boolean connected = false;
  public boolean followerConnected = false;
  public double positionRadians = 0.0;
  public double velocityRadiansPerSecond = 0.0;
  public double appliedVolts = 0.0;
  public double supplyCurrentAmps = 0.0;
  public double statorCurrentAmps = 0.0;
  public double followerStatorCurrentAmps = 0.0;
  public double temperatureCelsius = 0.0;
  public double followerTemperatureCelsius = 0.0;
  public boolean pieceSensorTripped = false;
  public boolean pieceSensorConnected = false;
}
