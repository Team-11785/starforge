package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.MotionMagicExpoTorqueCurrentFOC;

/** Motion Magic Expo with torque-current output; gains are in amps (Phoenix Pro). */
public class MotionMagicExpoTorqueCurrentRequest implements MotionMagicRequest {
  private final MotionMagicExpoTorqueCurrentFOC request = new MotionMagicExpoTorqueCurrentFOC(0.0);

  @Override
  public ControlRequest toward(double mechanismRotations, int slot) {
    return request.withPosition(mechanismRotations).withSlot(slot);
  }
}
