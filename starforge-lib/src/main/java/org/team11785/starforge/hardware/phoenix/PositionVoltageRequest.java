package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.PositionVoltage;

/** Position closed loop with a velocity feedforward and voltage output. */
public class PositionVoltageRequest implements PositionRequest {
  private final PositionVoltage request;

  public PositionVoltageRequest(boolean useFoc) {
    request = new PositionVoltage(0.0).withEnableFOC(useFoc);
  }

  @Override
  public ControlRequest at(double mechanismRotations, double mechanismRotationsPerSecond) {
    return request.withPosition(mechanismRotations).withVelocity(mechanismRotationsPerSecond);
  }
}
