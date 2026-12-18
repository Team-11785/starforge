package org.team11785.starforge.mechanism.seed;

/** The mechanism a seed corrects: its motor encoder reading, speed, and how to set it. */
public interface SeedTarget {
  double seedPosition();

  double seedVelocity();

  /** Sets what the motor encoder reads now, without moving. */
  void reseed(double position);
}
