package org.team11785.starforge.mechanism.seed;

/** Keeps a mechanism's motor encoder in step with an outside reference. Called once per loop. */
public interface PositionSeed {
  void update(SeedTarget target);
}
