package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.system.plant.DCMotor;

/**
 * Keeps the simulated stator current within the motors' limit by bounding the voltage around the
 * back-EMF, the way a motor controller's stator limit behaves.
 */
public class StatorCurrentClamp {
  private final DCMotor combinedMotors;
  private final double motorRadiansPerUnit;
  private final double maxVoltsAcrossWinding;

  public StatorCurrentClamp(
      DCMotor combinedMotors, double motorRadiansPerUnit, double totalStatorLimitAmps) {
    this.combinedMotors = combinedMotors;
    this.motorRadiansPerUnit = motorRadiansPerUnit;
    this.maxVoltsAcrossWinding = totalStatorLimitAmps * combinedMotors.rOhms;
  }

  public double clamp(double volts, double mechanismVelocity) {
    double backEmfVolts =
        mechanismVelocity * motorRadiansPerUnit / combinedMotors.KvRadPerSecPerVolt;
    return MathUtil.clamp(
        volts, backEmfVolts - maxVoltsAcrossWinding, backEmfVolts + maxVoltsAcrossWinding);
  }
}
