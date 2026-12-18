package org.team11785.starforge.mechanism.pivot;

import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * A pivoting arm, wrist or intake. Angles are radians with 0 horizontal and positive raising the
 * arm, so gravity scales with cos(angle).
 *
 * @param name the log prefix, for example "Pivot"
 * @param momentOfInertiaKgMetersSquared about the pivot axis
 * @param massKg the arm's mass, for the gravity load
 * @param centerOfMassRadiusMeters distance from the pivot axis to the center of mass
 * @param travel the soft limits
 * @param startingAngleRadians where the arm rests at boot (its hard stop); a rotor sensor is seeded
 *     with it, an absolute encoder ignores it
 * @param toleranceRadians how close counts as at the goal
 * @param encoder the rotor sensor, a CANcoder, or an external absolute encoder that seeds the rotor
 * @param hardwareLimits limit switches the Talon FX reads itself; {@link HardwareLimits#NONE} for
 *     none
 */
public record PivotConfig(
    String name,
    MotorGroupConfig motors,
    double momentOfInertiaKgMetersSquared,
    double massKg,
    double centerOfMassRadiusMeters,
    SoftLimits travel,
    double startingAngleRadians,
    double toleranceRadians,
    MechanismGains gains,
    MotionConstraints motion,
    PivotEncoder encoder,
    HardwareLimits hardwareLimits) {

  /** A pivot without hardware limit switches. */
  public PivotConfig(
      String name,
      MotorGroupConfig motors,
      double momentOfInertiaKgMetersSquared,
      double massKg,
      double centerOfMassRadiusMeters,
      SoftLimits travel,
      double startingAngleRadians,
      double toleranceRadians,
      MechanismGains gains,
      MotionConstraints motion,
      PivotEncoder encoder) {
    this(
        name,
        motors,
        momentOfInertiaKgMetersSquared,
        massKg,
        centerOfMassRadiusMeters,
        travel,
        startingAngleRadians,
        toleranceRadians,
        gains,
        motion,
        encoder,
        HardwareLimits.NONE);
  }

  /** A pivot on its rotor sensor, seeded with the starting angle at boot. */
  public PivotConfig(
      String name,
      MotorGroupConfig motors,
      double momentOfInertiaKgMetersSquared,
      double massKg,
      double centerOfMassRadiusMeters,
      SoftLimits travel,
      double startingAngleRadians,
      double toleranceRadians,
      MechanismGains gains,
      MotionConstraints motion) {
    this(
        name,
        motors,
        momentOfInertiaKgMetersSquared,
        massKg,
        centerOfMassRadiusMeters,
        travel,
        startingAngleRadians,
        toleranceRadians,
        gains,
        motion,
        PivotEncoder.rotor());
  }

  public PivotConfig withHardwareLimits(HardwareLimits limits) {
    return new PivotConfig(
        name,
        motors,
        momentOfInertiaKgMetersSquared,
        massKg,
        centerOfMassRadiusMeters,
        travel,
        startingAngleRadians,
        toleranceRadians,
        gains,
        motion,
        encoder,
        limits);
  }
}
