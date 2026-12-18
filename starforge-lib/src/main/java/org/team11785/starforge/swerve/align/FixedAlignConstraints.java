package org.team11785.starforge.swerve.align;

/** The same limits all the time. */
public class FixedAlignConstraints implements AlignConstraintsSource {
  private final AlignConstraints constraints;

  public FixedAlignConstraints(AlignConstraints constraints) {
    this.constraints = constraints;
  }

  @Override
  public AlignConstraints constraints() {
    return constraints;
  }
}
