package org.team11785.starforge.swerve.align;

import java.util.function.BooleanSupplier;

/** Slow limits while a condition holds (an elevator up, a button held), fast ones otherwise. */
public class SwitchedAlignConstraints implements AlignConstraintsSource {
  private final BooleanSupplier useSlow;
  private final AlignConstraints slow;
  private final AlignConstraints fast;

  public SwitchedAlignConstraints(
      BooleanSupplier useSlow, AlignConstraints slow, AlignConstraints fast) {
    this.useSlow = useSlow;
    this.slow = slow;
    this.fast = fast;
  }

  @Override
  public AlignConstraints constraints() {
    return useSlow.getAsBoolean() ? slow : fast;
  }
}
