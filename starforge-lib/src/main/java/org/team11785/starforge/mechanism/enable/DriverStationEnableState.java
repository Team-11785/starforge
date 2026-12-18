package org.team11785.starforge.mechanism.enable;

import edu.wpi.first.wpilibj.DriverStation;

/** The Driver Station's enable state, which AdvantageKit logs and replays. */
public class DriverStationEnableState implements EnableState {
  @Override
  public boolean isEnabled() {
    return DriverStation.isEnabled();
  }
}
