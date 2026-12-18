package org.team11785.starforge.mechanism.seed;

/** Records nothing: for tests, which cannot load AdvantageKit. */
public class NoSeedRecorder implements SeedRecorder {
  @Override
  public void record(double disagreement, int reseeds, boolean skipDetected) {}
}
