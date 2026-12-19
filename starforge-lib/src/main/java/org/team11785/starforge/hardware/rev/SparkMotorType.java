package org.team11785.starforge.hardware.rev;

import edu.wpi.first.math.system.plant.DCMotor;

/**
 * A brushless REV motor. The NEO and NEO 550 report speed from hall sensors; the NEO Vortex has a
 * quadrature encoder. The two have different velocity filter settings on the Spark.
 */
public enum SparkMotorType {
  NEO(true),
  NEO_VORTEX(false),
  NEO_550(true);

  private static final int ONE_MOTOR = 1;

  private final boolean hallSensor;

  SparkMotorType(boolean hallSensor) {
    this.hallSensor = hallSensor;
  }

  /** Whether the Spark filters this motor's speed through its hall-sensor (UVW) settings. */
  public boolean hallSensor() {
    return hallSensor;
  }

  /** One motor's model, for {@code Gearbox.motor} and the sim. */
  public DCMotor dcMotor() {
    return switch (this) {
      case NEO -> DCMotor.getNEO(ONE_MOTOR);
      case NEO_VORTEX -> DCMotor.getNeoVortex(ONE_MOTOR);
      case NEO_550 -> DCMotor.getNeo550(ONE_MOTOR);
    };
  }
}
