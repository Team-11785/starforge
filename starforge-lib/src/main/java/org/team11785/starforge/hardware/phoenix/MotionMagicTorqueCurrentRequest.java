package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.MotionMagicTorqueCurrentFOC;

/** Motion Magic trapezoid with torque-current output; gains are in amps (Phoenix Pro). */
public class MotionMagicTorqueCurrentRequest implements MotionMagicRequest {
  private final MotionMagicTorqueCurrentFOC request = new MotionMagicTorqueCurrentFOC(0.0);

  @Override
  public ControlRequest toward(double mechanismRotations, int slot) {
    return request.withPosition(mechanismRotations).withSlot(slot);
  }
}
