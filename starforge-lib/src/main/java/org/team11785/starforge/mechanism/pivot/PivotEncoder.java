package org.team11785.starforge.mechanism.pivot;

/**
 * A pivot's angle sensor. A CANcoder must read 0 with the arm horizontal (Arm_Cosine gravity
 * depends on it): set {@code magnetOffsetRotations} to minus its raw reading there.
 *
 * @param type rotor sensor, fused CANcoder or remote CANcoder
 * @param canId the CANcoder's id on the pivot motor's bus, unused for the rotor
 * @param magnetOffsetRotations added to the raw CANcoder reading
 * @param clockwisePositive whether the CANcoder counts up turning clockwise (facing its LED)
 * @param sensorToMechanismRatio CANcoder rotations per arm rotation (1 on the arm shaft)
 */
public record PivotEncoder(
    PivotEncoderType type,
    int canId,
    double magnetOffsetRotations,
    boolean clockwisePositive,
    double sensorToMechanismRatio) {
  private static final int NO_DEVICE = -1;
  private static final double NO_OFFSET = 0.0;
  private static final double ON_THE_ARM_SHAFT = 1.0;

  public static PivotEncoder rotor() {
    return new PivotEncoder(PivotEncoderType.ROTOR, NO_DEVICE, NO_OFFSET, false, ON_THE_ARM_SHAFT);
  }

  /** A CANcoder on the arm shaft fused with the rotor sensor (Phoenix Pro). */
  public static PivotEncoder fusedCANcoder(
      int canId, double magnetOffsetRotations, boolean clockwisePositive) {
    return new PivotEncoder(
        PivotEncoderType.FUSED_CANCODER,
        canId,
        magnetOffsetRotations,
        clockwisePositive,
        ON_THE_ARM_SHAFT);
  }

  /** A CANcoder on the arm shaft used directly as the feedback sensor. */
  public static PivotEncoder remoteCANcoder(
      int canId, double magnetOffsetRotations, boolean clockwisePositive) {
    return new PivotEncoder(
        PivotEncoderType.REMOTE_CANCODER,
        canId,
        magnetOffsetRotations,
        clockwisePositive,
        ON_THE_ARM_SHAFT);
  }

  /**
   * A duty-cycle absolute encoder (REV through-bore) on the pivot Spark's data port, which the
   * Spark closes its loop on. It must read 0 with the arm horizontal.
   *
   * @param offsetRotations added to the raw reading, like a CANcoder's magnet offset
   * @param inverted whether the encoder counts down as the arm rises; stored in {@code
   *     clockwisePositive}
   */
  public static PivotEncoder sparkAbsolute(double offsetRotations, boolean inverted) {
    return new PivotEncoder(
        PivotEncoderType.SPARK_ABSOLUTE, NO_DEVICE, offsetRotations, inverted, ON_THE_ARM_SHAFT);
  }

  /**
   * An absolute encoder wired to the Systemcore (duty-cycle, analog, potentiometer). A Talon FX
   * cannot close its 1 kHz loop on it, so the Talon runs on its rotor sensor, seeded with the
   * starting angle; build the pivot with an {@code ExternalPositionSeed} to set and check it from
   * the encoder.
   */
  public static PivotEncoder externalAbsolute() {
    return new PivotEncoder(
        PivotEncoderType.EXTERNAL_ABSOLUTE, NO_DEVICE, NO_OFFSET, false, ON_THE_ARM_SHAFT);
  }
}
