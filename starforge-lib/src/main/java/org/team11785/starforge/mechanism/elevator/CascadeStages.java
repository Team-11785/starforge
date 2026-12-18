package org.team11785.starforge.mechanism.elevator;

/** Cascade rigging: every stage moves at a fixed fraction of the carriage. */
public class CascadeStages implements StageKinematics {
  private final int stageCount;

  public CascadeStages(int stageCount) {
    this.stageCount = stageCount;
  }

  @Override
  public int stageCount() {
    return stageCount;
  }

  @Override
  public void fillStageTravels(double carriageTravelMeters, double[] stageTravelsMeters) {
    int movingParts = stageCount + 1;
    for (int stage = 0; stage < stageCount; stage++) {
      stageTravelsMeters[stage] = carriageTravelMeters * (stageCount - stage) / movingParts;
    }
  }
}
