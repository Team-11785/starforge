package org.team11785.starforge.mechanism;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * Logs a mechanism's ends of travel and which of them have a limit switch, so {@code starforge
 * health} can tell a dead switch from one that was never fitted.
 */
public class TravelLog {
  private final SoftLimits travel;
  private final HardwareLimits hardwareLimits;
  private final String minimumKey;
  private final String maximumKey;
  private final String hasForwardLimitKey;
  private final String hasReverseLimitKey;

  public TravelLog(String mechanismName, SoftLimits travel, HardwareLimits hardwareLimits) {
    this.travel = travel;
    this.hardwareLimits = hardwareLimits;
    minimumKey = mechanismName + "/TravelMinimum";
    maximumKey = mechanismName + "/TravelMaximum";
    hasForwardLimitKey = mechanismName + "/HasForwardLimit";
    hasReverseLimitKey = mechanismName + "/HasReverseLimit";
  }

  public void write() {
    Logger.recordOutput(minimumKey, travel.minimum());
    Logger.recordOutput(maximumKey, travel.maximum());
    Logger.recordOutput(hasForwardLimitKey, hardwareLimits.forward().enabled());
    Logger.recordOutput(hasReverseLimitKey, hardwareLimits.reverse().enabled());
  }
}
