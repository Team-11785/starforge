package org.team11785.starforge.mechanism.tunable;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

/**
 * A dashboard number under {@code /Tuning/<key>}. AdvantageKit logs it as an input, so a replay
 * reads the value the robot saw instead of the dashboard.
 */
public class LoggedTunableNumber implements TunableNumber {
  private static final String TABLE = "/Tuning/";

  private final LoggedNetworkNumber number;

  public LoggedTunableNumber(String key, double defaultValue) {
    number = new LoggedNetworkNumber(TABLE + key, defaultValue);
  }

  @Override
  public double get() {
    return number.get();
  }
}
