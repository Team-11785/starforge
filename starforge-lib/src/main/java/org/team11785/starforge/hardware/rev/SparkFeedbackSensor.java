package org.team11785.starforge.hardware.rev;

/** The sensor a Spark closes its loop on. */
public enum SparkFeedbackSensor {
  /** The motor's own encoder (hall sensor or Vortex encoder). */
  MOTOR_ENCODER,
  /** A duty-cycle absolute encoder (REV through-bore) on the data port. */
  DATA_PORT_ABSOLUTE
}
