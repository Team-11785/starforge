package org.team11785.starforge.swerve.sim;

import org.wpilib.math.system.DCMotor;

/**
 * A motor controller's supply current limit: what one motor may draw from the battery. The stator
 * limit caps push and heat; this one caps battery sag.
 *
 * @param motor the motor on its own shaft, without gearing
 */
public record SupplyCurrentLimit(DCMotor motor, double amps) {

  /**
   * The largest part of the requested voltage that keeps the battery current within the limit. The
   * battery gives {@code V · (V − back EMF) / R} watts, solved here for V.
   */
  public double limit(double requestedVolts, double rotorRadPerSec, double batteryVolts) {
    double backEmf = Math.signum(requestedVolts) * rotorRadPerSec / motor.Kv;
    double mostVolts =
        (backEmf + Math.sqrt(backEmf * backEmf + 4.0 * amps * batteryVolts * motor.R)) / 2.0;
    return Math.copySign(Math.min(Math.abs(requestedVolts), mostVolts), requestedVolts);
  }
}
