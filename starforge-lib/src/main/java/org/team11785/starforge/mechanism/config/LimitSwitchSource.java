package org.team11785.starforge.mechanism.config;

/**
 * One hardware limit: the Talon FX or Spark cuts output toward it in its own 1 kHz loop, and can
 * set its position to a known value each time it is hit.
 *
 * @param type where the switch is wired
 * @param remoteSensorId the CANdi, CANcoder or CANrange id; unused for the Talon pin and the Spark
 *     data port
 * @param normallyClosed true for a normally-closed switch (recommended: a cut wire reads pressed)
 * @param autosetPosition whether hitting the switch sets the position to {@code autosetValue}
 * @param autosetValue the position at the switch, in mechanism units (m or rad)
 */
public record LimitSwitchSource(
    LimitSwitchSourceType type,
    int remoteSensorId,
    boolean normallyClosed,
    boolean autosetPosition,
    double autosetValue) {
  private static final int NO_REMOTE = -1;
  private static final double NO_AUTOSET_VALUE = 0.0;

  public static final LimitSwitchSource DISABLED =
      new LimitSwitchSource(
          LimitSwitchSourceType.DISABLED, NO_REMOTE, false, false, NO_AUTOSET_VALUE);

  /** A switch on the Talon's own limit pin, stopping the motor but not zeroing. */
  public static LimitSwitchSource talonPin(boolean normallyClosed) {
    return new LimitSwitchSource(
        LimitSwitchSourceType.TALON_PIN, NO_REMOTE, normallyClosed, false, NO_AUTOSET_VALUE);
  }

  /** A switch on a Spark's data port, stopping the motor but not zeroing. */
  public static LimitSwitchSource sparkDataPort(boolean normallyClosed) {
    return new LimitSwitchSource(
        LimitSwitchSourceType.SPARK_DATA_PORT, NO_REMOTE, normallyClosed, false, NO_AUTOSET_VALUE);
  }

  /** A switch on a remote CANdi, CANcoder or CANrange. */
  public static LimitSwitchSource remote(
      LimitSwitchSourceType type, int remoteSensorId, boolean normallyClosed) {
    return new LimitSwitchSource(type, remoteSensorId, normallyClosed, false, NO_AUTOSET_VALUE);
  }

  /** The same switch, also setting the position to {@code value} every time it is hit. */
  public LimitSwitchSource withAutoset(double value) {
    return new LimitSwitchSource(type, remoteSensorId, normallyClosed, true, value);
  }

  public boolean enabled() {
    return type != LimitSwitchSourceType.DISABLED;
  }
}
