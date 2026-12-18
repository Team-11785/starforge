package org.team11785.starforge.feedback.led.status;

import edu.wpi.first.hal.AllianceStationID;
import edu.wpi.first.wpilibj.DriverStation;

/** The Driver Station state, read without the {@code Optional} that {@code getAlliance} builds. */
public class DriverStationMatchState implements MatchState {
  @Override
  public boolean isEnabled() {
    return DriverStation.isEnabled();
  }

  @Override
  public boolean isTeleop() {
    return DriverStation.isTeleop();
  }

  @Override
  public double matchTimeSeconds() {
    return DriverStation.getMatchTime();
  }

  @Override
  public boolean isRedAlliance() {
    AllianceStationID station = DriverStation.getRawAllianceStation();
    return station == AllianceStationID.Red1
        || station == AllianceStationID.Red2
        || station == AllianceStationID.Red3;
  }

  @Override
  public boolean isBlueAlliance() {
    AllianceStationID station = DriverStation.getRawAllianceStation();
    return station == AllianceStationID.Blue1
        || station == AllianceStationID.Blue2
        || station == AllianceStationID.Blue3;
  }
}
