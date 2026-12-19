package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MechanismUnits;

/**
 * Converts Starforge's mechanism units and volt gains to what a Spark expects.
 *
 * <p>The encoder conversion factors make the Spark itself count in mechanism units (meters for an
 * elevator, radians for anything rotary), so setpoints, soft limits and kS/kV/kA/kG need no further
 * conversion. Two things still differ from a Talon: the Spark reports velocity in RPM before its
 * velocity factor, and its PID output is a duty cycle, not volts, with kD per millisecond (REV's
 * closed-loop units table). With voltage compensation at {@code nominalVolts} a duty cycle of 1 is
 * {@code nominalVolts}, so kP and kD divide by it.
 */
public class SparkUnits {
  private static final double SECONDS_PER_MINUTE = 60.0;
  private static final double MILLISECONDS_PER_SECOND = 1000.0;
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  private final MechanismUnits units;
  private final double nominalVolts;

  public SparkUnits(MechanismUnits units, double nominalVolts) {
    this.units = units;
    this.nominalVolts = nominalVolts;
  }

  /** Mechanism units per motor rotation: the motor encoder's position conversion factor. */
  public double positionFactor() {
    return units.unitsPerMechanismRotation() / units.sensorToMechanismRatio();
  }

  /** Mechanism units per second per motor RPM: the motor encoder's velocity conversion factor. */
  public double velocityFactor() {
    return positionFactor() / SECONDS_PER_MINUTE;
  }

  /** Spark kP, duty cycle per unit of error, from volts per unit. */
  public double proportionalGain(double kpVoltsPerUnit) {
    return kpVoltsPerUnit / nominalVolts;
  }

  /** Spark kD, duty cycle per (unit per millisecond), from volts per unit/s. */
  public double derivativeGain(double kdVoltSecondsPerUnit) {
    return kdVoltSecondsPerUnit * MILLISECONDS_PER_SECOND / nominalVolts;
  }

  /** The kCos ratio that turns a radian position into the rotations the Spark's cosine takes. */
  public static double cosineRatioForRadians() {
    return 1.0 / RADIANS_PER_ROTATION;
  }

  /** Radians of output per rotation of an absolute encoder geared to the output. */
  public static double absolutePositionFactor(double encoderRotationsPerMechanismRotation) {
    return RADIANS_PER_ROTATION / encoderRotationsPerMechanismRotation;
  }

  public static double velocityFactorFor(double positionFactor) {
    return positionFactor / SECONDS_PER_MINUTE;
  }

  /**
   * REV's zero offset, the raw reading in [0, 1) that should report as zero, from Starforge's
   * offset that is added to the raw reading (the CANcoder convention).
   */
  public static double zeroOffsetFromAddedOffset(double addedOffsetRotations) {
    double offset = -addedOffsetRotations % 1.0;
    return offset < 0.0 ? offset + 1.0 : offset;
  }
}
