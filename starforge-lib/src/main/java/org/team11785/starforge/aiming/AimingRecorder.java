package org.team11785.starforge.aiming;

import org.team11785.starforge.aiming.ready.ReadyToShootGate;
import org.team11785.starforge.aiming.ready.ShotConditions;

/**
 * Strategy: where {@link ShotAimer} writes each loop's shot and gate. {@link
 * AdvantageKitAimingRecorder} logs under {@code Aiming/}; tests record into memory.
 */
public interface AimingRecorder {
  void record(
      MovingShotSolution solution,
      ReadyToShootGate gate,
      ShotConditions conditions,
      double aimErrorRadians,
      double aimToleranceRadians);
}
