package org.team11785.starforge.hardware.phoenix;

import org.team11785.starforge.mechanism.config.ControlOutput;

/** Picks the position request for a closed-loop output. */
public final class PositionRequests {
  private PositionRequests() {}

  public static PositionRequest forOutput(ControlOutput output, boolean useFoc) {
    return switch (output) {
      case VOLTAGE -> new PositionVoltageRequest(useFoc);
      case TORQUE_CURRENT_FOC -> new PositionTorqueCurrentRequest();
    };
  }
}
