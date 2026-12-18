package org.team11785.starforge.mechanism.seed;

/** No outside reference: the motor encoder is trusted as it is. */
public class NoPositionSeed implements PositionSeed {
  @Override
  public void update(SeedTarget target) {}
}
