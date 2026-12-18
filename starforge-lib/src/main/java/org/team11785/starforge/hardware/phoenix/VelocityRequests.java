package org.team11785.starforge.hardware.phoenix;

import org.team11785.starforge.mechanism.config.ControlOutput;

/** Picks the velocity request for a closed-loop output. */
public final class VelocityRequests {
  private VelocityRequests() {}

  public static VelocityRequest forOutput(ControlOutput output, boolean useFoc) {
    return switch (output) {
      case VOLTAGE -> new VelocityVoltageRequest(useFoc);
      case TORQUE_CURRENT_FOC -> new VelocityTorqueCurrentRequest();
    };
  }
}
