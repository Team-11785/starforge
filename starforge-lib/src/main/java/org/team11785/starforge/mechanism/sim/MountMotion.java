package org.team11785.starforge.mechanism.sim;

/**
 * How the thing a simulated pivot hangs from moves, in the pivot's plane of rotation: the frame's
 * angle from world horizontal and the acceleration of the pivot axis. A pivot on an elevator
 * carriage feels the carriage accelerate; a wrist on an arm is tilted by the arm.
 */
public interface MountMotion {
  double frameAngleRadians();

  double horizontalAccelerationMetersPerSecondSquared();

  double verticalAccelerationMetersPerSecondSquared();
}
