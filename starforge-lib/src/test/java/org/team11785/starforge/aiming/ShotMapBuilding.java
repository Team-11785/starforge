package org.team11785.starforge.aiming;

import java.util.List;
import org.junit.jupiter.api.function.Executable;

/** Builds a shot map, for {@code assertThrows} without a lambda. */
final class ShotMapBuilding implements Executable {
  private final List<ShotSolution> rows;

  ShotMapBuilding(List<ShotSolution> rows) {
    this.rows = rows;
  }

  @Override
  public void execute() {
    new InterpolatedShotMap(rows);
  }
}
