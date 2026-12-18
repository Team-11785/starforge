package org.team11785.starforge.mechanism.elevator;

/** How far each intermediate stage has travelled for a given carriage travel. */
public interface StageKinematics {
  int stageCount();

  /** Fills one travel per stage, innermost-driven stage first, without allocating. */
  void fillStageTravels(double carriageTravelMeters, double[] stageTravelsMeters);
}
