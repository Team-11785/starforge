package org.team11785.starforge.mechanism.pivot;

/**
 * Where a pivot's angle comes from. Only the rotor sensor needs the arm on its hard stop at boot; a
 * CANcoder knows the absolute angle. Fused needs Phoenix Pro; remote works without it.
 */
public enum PivotEncoderType {
  ROTOR(false),
  FUSED_CANCODER(true),
  REMOTE_CANCODER(true);

  private final boolean readsAbsoluteAngle;

  PivotEncoderType(boolean readsAbsoluteAngle) {
    this.readsAbsoluteAngle = readsAbsoluteAngle;
  }

  public boolean readsAbsoluteAngle() {
    return readsAbsoluteAngle;
  }
}
