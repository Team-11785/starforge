package org.team11785.starforge.diagnostics;

/** Where measured stage durations go: a log, a dashboard, or a test. */
public interface StageDurationRecorder {
  void record(TimedStage stage, double durationMilliseconds);
}
