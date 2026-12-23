package org.team11785.starforge.mechanism.tunable;

import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

/**
 * A dashboard number under {@code /Tunables/Tuning/<key>}. AdvantageKit logs every WPILib tunable
 * as an input, so a replay reads the value the robot saw instead of the dashboard.
 */
public class LoggedTunableNumber implements TunableNumber {
  private static final String TABLE = "Tuning/";

  private final TunableDouble number;

  public LoggedTunableNumber(String key, double defaultValue) {
    number = Tunables.addDouble(TABLE + key, defaultValue);
  }

  @Override
  public double get() {
    return number.get();
  }
}
