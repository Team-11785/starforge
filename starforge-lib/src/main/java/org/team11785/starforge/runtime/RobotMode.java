package org.team11785.starforge.runtime;

import org.wpilib.framework.RobotBase;

/**
 * How the code is running. Always {@link #REAL} on a Systemcore. On a laptop it is {@link #SIM}, or
 * {@link #REPLAY} when the environment variable {@link #SIM_MODE_ENV_VAR} is {@code REPLAY}, which
 * is what {@code starforge replay-check} sets.
 */
public enum RobotMode {
  REAL,
  SIM,
  REPLAY;

  /** Environment variable that picks the desktop mode: unset or SIM, or REPLAY. */
  public static final String SIM_MODE_ENV_VAR = "ROBOT_SIM_MODE";

  private static final String REPLAY_VALUE = "REPLAY";

  /** The mode of this process. Needs the HAL, so robot code only; tests use {@link #resolve}. */
  public static RobotMode current() {
    return resolve(RobotBase.isReal(), System.getenv(SIM_MODE_ENV_VAR));
  }

  /**
   * @param simModeValue the value of {@link #SIM_MODE_ENV_VAR}, or null when unset
   */
  public static RobotMode resolve(boolean onRoboRio, String simModeValue) {
    if (onRoboRio) {
      return REAL;
    }
    return REPLAY_VALUE.equalsIgnoreCase(simModeValue) ? REPLAY : SIM;
  }
}
