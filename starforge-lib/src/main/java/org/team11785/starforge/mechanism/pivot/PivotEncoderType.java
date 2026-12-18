package org.team11785.starforge.mechanism.pivot;

/**
 * Where a pivot's angle comes from. Only the rotor sensor needs the arm on its hard stop at boot; a
 * CANcoder knows the absolute angle. Fused needs Phoenix Pro; remote works without it. With an
 * external absolute encoder the Talon still runs on its rotor sensor ({@link #readsAbsoluteAngle()}
 * is false) and an {@code ExternalPositionSeed} sets it from the roboRIO-wired encoder.
 */
public enum PivotEncoderType {
  ROTOR(false),
  FUSED_CANCODER(true),
  REMOTE_CANCODER(true),
  EXTERNAL_ABSOLUTE(false);

  private final boolean readsAbsoluteAngle;

  PivotEncoderType(boolean readsAbsoluteAngle) {
    this.readsAbsoluteAngle = readsAbsoluteAngle;
  }

  /** Whether the Talon's own feedback sensor knows the absolute angle at boot. */
  public boolean readsAbsoluteAngle() {
    return readsAbsoluteAngle;
  }
}
