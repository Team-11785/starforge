package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.field.AllianceFlip;
import org.wpilib.driverstation.RobotState;
import org.wpilib.system.Timer;

/** The match state the Driver Station reports, which AdvantageKit logs and replays. */
public class DriverStationMatchState implements MatchState {
  @Override
  public boolean isEnabled() {
    return RobotState.isEnabled();
  }

  @Override
  public boolean isTeleop() {
    return RobotState.isTeleop();
  }

  @Override
  public double matchTimeSeconds() {
    return Timer.getMatchTime();
  }

  @Override
  public boolean isRedAlliance() {
    return AllianceFlip.isRedAlliance();
  }

  @Override
  public boolean isBlueAlliance() {
    return AllianceFlip.isBlueAlliance();
  }
}
