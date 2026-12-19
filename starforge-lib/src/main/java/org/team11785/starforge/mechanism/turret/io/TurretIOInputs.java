package org.team11785.starforge.mechanism.turret.io;

import org.littletonrobotics.junction.AutoLog;

/** What a turret's hardware reports each loop. Angles are radians, counter-clockwise. */
@AutoLog
public class TurretIOInputs {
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
}
