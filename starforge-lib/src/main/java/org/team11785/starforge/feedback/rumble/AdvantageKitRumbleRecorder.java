package org.team11785.starforge.feedback.rumble;

import org.littletonrobotics.junction.Logger;

/**
 * Records {@code <prefix>/State}, {@code Priority} and {@code Strength} as AdvantageKit outputs.
 */
public class AdvantageKitRumbleRecorder implements RumbleRecorder {
  private static final String NO_STATE = "None";
  private static final int NO_PRIORITY = -1;

  private final String stateKey;
  private final String priorityKey;
  private final String strengthKey;

  /** {@code prefix} is for example {@code "Rumble/Driver"}. */
  public AdvantageKitRumbleRecorder(String prefix) {
    stateKey = prefix + "/State";
    priorityKey = prefix + "/Priority";
    strengthKey = prefix + "/Strength";
  }

  @Override
  public void record(RumbleState state, double strength) {
    Logger.recordOutput(stateKey, state == null ? NO_STATE : state.name());
    Logger.recordOutput(priorityKey, state == null ? NO_PRIORITY : state.priority());
    Logger.recordOutput(strengthKey, strength);
  }
}
