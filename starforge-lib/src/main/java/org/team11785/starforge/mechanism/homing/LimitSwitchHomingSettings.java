package org.team11785.starforge.mechanism.homing;

/**
 * How to home on a Systemcore limit switch, in the mechanism's units.
 *
 * @param volts the slow drive toward the switch (negative for a switch at the bottom)
 * @param switchPosition what the encoder is set to when the switch closes (m or rad)
 */
public record LimitSwitchHomingSettings(double volts, double switchPosition) {}
