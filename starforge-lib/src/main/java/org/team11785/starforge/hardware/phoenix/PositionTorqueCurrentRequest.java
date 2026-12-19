package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.PositionTorqueCurrentFOC;

/** Position closed loop with a velocity feedforward and torque-current output (Phoenix Pro). */
public class PositionTorqueCurrentRequest implements PositionRequest {
  private final PositionTorqueCurrentFOC request = new PositionTorqueCurrentFOC(0.0);

  @Override
  public ControlRequest at(double mechanismRotations, double mechanismRotationsPerSecond) {
    return request.withPosition(mechanismRotations).withVelocity(mechanismRotationsPerSecond);
  }
}
