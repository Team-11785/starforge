package org.team11785.starforge.mechanism.seed;

/** Where a seed's per-loop state goes: the log on a robot, nothing in a test. */
public interface SeedRecorder {
  void record(double disagreement, int reseeds, boolean skipDetected);
}
