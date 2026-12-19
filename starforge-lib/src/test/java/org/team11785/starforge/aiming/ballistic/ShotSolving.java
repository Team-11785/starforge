package org.team11785.starforge.aiming.ballistic;

import org.junit.jupiter.api.function.Executable;

/** Solves one shot, for {@code assertThrows} without a lambda. */
final class ShotSolving implements Executable {
  private final BallisticShotModel model;
  private final double distanceMeters;

  ShotSolving(BallisticShotModel model, double distanceMeters) {
    this.model = model;
    this.distanceMeters = distanceMeters;
  }

  @Override
  public void execute() {
    model.solve(distanceMeters);
  }
}
