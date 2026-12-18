package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;

/** A reusable Motion Magic request aimed at a position in mechanism rotations. */
public interface MotionMagicRequest {
  /** The request toward a position using the given gain slot (0 to 2). */
  ControlRequest toward(double mechanismRotations, int slot);
}
