package org.team11785.starforge.mechanism.sim;

/**
 * An outside force (N, linear) or torque (N·m, rotary) on the mechanism output, positive when it
 * pushes toward negative positions, like gravity on an elevator.
 */
public interface PlantLoad {
  double opposingEffort(double position);
}
