package org.team11785.starforge.superstructure;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.aiming.AimingRecorder;
import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.aiming.ready.ReadyToShootGate;
import org.team11785.starforge.aiming.ready.ShotBlocker;
import org.team11785.starforge.aiming.ready.ShotConditions;

/** Records each change of the gate's blocker, in place of AdvantageKit in a test. */
final class BlockerHistory implements AimingRecorder {
  private final List<ShotBlocker> changes = new ArrayList<>();

  @Override
  public void record(
      MovingShotSolution solution,
      ReadyToShootGate gate,
      ShotConditions conditions,
      double aimErrorRadians,
      double aimToleranceRadians) {
    ShotBlocker now = gate.blockedBy();
    if (changes.isEmpty() || changes.get(changes.size() - 1) != now) {
      changes.add(now);
    }
  }

  List<ShotBlocker> changes() {
    return changes;
  }
}
