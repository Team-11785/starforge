package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;

/** A reusable velocity closed-loop request in mechanism rotations per second. */
public interface VelocityRequest {
  ControlRequest at(double mechanismRotationsPerSecond);
}
