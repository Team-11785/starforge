package org.team11785.starforge.swerve.align;

/** Which limits an alignment uses right now. Read every loop, so it may change mid-move. */
public interface AlignConstraintsSource {
  AlignConstraints constraints();
}
