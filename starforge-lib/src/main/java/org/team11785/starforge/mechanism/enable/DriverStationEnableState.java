package org.team11785.starforge.mechanism.enable;

import org.wpilib.driverstation.RobotState;

/** The Driver Station's enable state, which AdvantageKit logs and replays. */
public class DriverStationEnableState implements EnableState {
  @Override
  public boolean isEnabled() {
    return RobotState.isEnabled();
  }
}
