package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;

/**
 * A reusable position closed-loop request with a velocity feedforward, in mechanism rotations. The
 * Talon adds kV times the velocity, so a target that moves every loop is followed without lag.
 */
public interface PositionRequest {
  ControlRequest at(double mechanismRotations, double mechanismRotationsPerSecond);
}
