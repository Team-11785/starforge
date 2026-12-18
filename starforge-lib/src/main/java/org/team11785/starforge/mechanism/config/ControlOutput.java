package org.team11785.starforge.mechanism.config;

/**
 * What the closed loop commands. With {@link #TORQUE_CURRENT_FOC} the gains are in amps instead of
 * volts (kP amps per unit, kG amps, ...), and the Talon FX needs a Phoenix Pro license; without one
 * it refuses the request. Voltage requests ({@code runVoltage}) stay in volts either way.
 */
public enum ControlOutput {
  VOLTAGE,
  TORQUE_CURRENT_FOC
}
