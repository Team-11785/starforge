package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.ControlOutput;

/** Wraps a closed-loop control for the output the Talon would command. */
public final class SimOutputs {
  private SimOutputs() {}

  public static SimControl forOutput(
      ControlOutput output, SimControl closedLoop, SimPlant plant, int motorCount) {
    return switch (output) {
      case VOLTAGE -> closedLoop;
      case TORQUE_CURRENT_FOC -> new TorqueCurrentControl(closedLoop, plant, motorCount);
    };
  }

  public static SimControl neutral(boolean brakeWhenIdle, SimPlant plant) {
    return brakeWhenIdle ? new NeutralControl() : new CoastControl(plant);
  }
}
