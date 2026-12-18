package org.team11785.starforge.diagnostics;

/** Keeps the last stage and duration it was given, so a test can check what was recorded. */
class LastDurationRecorder implements StageDurationRecorder {
  TimedStage lastStage;
  double lastDurationMilliseconds = Double.NaN;

  @Override
  public void record(TimedStage stage, double durationMilliseconds) {
    lastStage = stage;
    lastDurationMilliseconds = durationMilliseconds;
  }
}
