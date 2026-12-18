package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;

/** A reusable Motion Magic request aimed at a position in mechanism rotations. */
public interface MotionMagicRequest {
  ControlRequest toward(double mechanismRotations);
}
