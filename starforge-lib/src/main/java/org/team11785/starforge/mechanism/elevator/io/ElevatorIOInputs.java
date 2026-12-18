package org.team11785.starforge.mechanism.elevator.io;

import org.littletonrobotics.junction.AutoLog;

/** What an elevator's hardware reports each loop. Heights are carriage travel in meters. */
@AutoLog
public class ElevatorIOInputs {
  public boolean connected = false;
  public boolean followerConnected = false;
  public double positionMeters = 0.0;
  public double velocityMetersPerSecond = 0.0;
  public double appliedVolts = 0.0;
  public double supplyCurrentAmps = 0.0;
  public double statorCurrentAmps = 0.0;
  public double followerStatorCurrentAmps = 0.0;
  public double temperatureCelsius = 0.0;
  public double followerTemperatureCelsius = 0.0;
  public boolean forwardLimit = false;
  public boolean reverseLimit = false;
}
