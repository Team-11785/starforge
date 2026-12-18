package org.team11785.starforge.diagnostics;

import org.littletonrobotics.junction.Logger;

/** Writes stage durations as AdvantageKit outputs under each stage's log key. */
public class AdvantageKitStageRecorder implements StageDurationRecorder {
  @Override
  public void record(TimedStage stage, double durationMilliseconds) {
    Logger.recordOutput(stage.logKey(), durationMilliseconds);
  }
}
