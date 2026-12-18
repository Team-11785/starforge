package org.team11785.starforge.swerve.align;

import java.util.function.BooleanSupplier;

/** A condition the test flips by hand. */
class HeldFlag implements BooleanSupplier {
  private final boolean[] flag;

  HeldFlag(boolean[] flag) {
    this.flag = flag;
  }

  @Override
  public boolean getAsBoolean() {
    return flag[0];
  }
}
