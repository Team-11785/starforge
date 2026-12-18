package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.system.plant.DCMotor;
import org.team11785.starforge.mechanism.config.Gearbox;

/**
 * How far the simulated mechanism differs from the model the gains were computed from. A factor of
 * 1.2 makes the plant 20% heavier or its kV 20% higher than the controller believes, so a step test
 * has to rely on the feedback gains instead of a perfect feedforward.
 *
 * @param inertiaScale multiplies the mass or moment of inertia (and so the gravity load)
 * @param kVScale multiplies the plant's volts per unit/s
 */
public record PlantMismatch(double inertiaScale, double kVScale) {
  private static final double SAME = 1.0;
  private static final int ONE_MOTOR = 1;

  public static final PlantMismatch NONE = new PlantMismatch(SAME, SAME);

  public double scaleInertia(double inertia) {
    return inertia * inertiaScale;
  }

  /** The gearbox with a motor whose free speed, and so kV, is scaled. */
  public Gearbox applyTo(Gearbox gearbox) {
    DCMotor motor = gearbox.motor();
    DCMotor scaled =
        new DCMotor(
            motor.nominalVoltageVolts,
            motor.stallTorqueNewtonMeters,
            motor.stallCurrentAmps,
            motor.freeCurrentAmps,
            motor.freeSpeedRadPerSec / kVScale,
            ONE_MOTOR);
    return new Gearbox(scaled, gearbox.motorCount(), gearbox.reduction());
  }
}
