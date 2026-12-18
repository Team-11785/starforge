package org.team11785.starforge.mechanism.sim;

/** What every simulated mechanism shares: the battery and the loop timing. */
public record SimEnvironment(BatteryVoltage battery, SimStepping stepping) {

  public static SimEnvironment nominal() {
    return new SimEnvironment(new NominalBattery(), SimStepping.talonRate());
  }
}
