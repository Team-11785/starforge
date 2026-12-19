package org.team11785.starforge.hardware.rev;

/**
 * Which Spark gravity term carries kG: the constant kG for an elevator, or kCos for an arm whose
 * angle reads 0 at horizontal. The Spark applies either one only in position and MAXMotion position
 * control. Only one is ever written: REVLib 2026 drops a kG written after a kCos in the same slot,
 * even a kCos of zero, and warns.
 */
public enum SparkGravityType {
  CONSTANT(false),
  COSINE(true);

  private final boolean cosine;

  SparkGravityType(boolean cosine) {
    this.cosine = cosine;
  }

  /** Writes kG as this type's gravity term, and nothing for the other one. */
  public void write(SparkConfigTarget target, int slot, double kG) {
    if (cosine) {
      target.cosineGravity(slot, kG, SparkUnits.cosineRatioForRadians());
    } else {
      target.constantGravity(slot, kG);
    }
  }
}
