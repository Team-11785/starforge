package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.VelocityVoltage;

/** Velocity closed loop with voltage output. */
public class VelocityVoltageRequest implements VelocityRequest {
  private final VelocityVoltage request;

  public VelocityVoltageRequest(boolean useFoc) {
    request = new VelocityVoltage(0.0).withEnableFOC(useFoc);
  }

  @Override
  public ControlRequest at(double mechanismRotationsPerSecond) {
    return request.withVelocity(mechanismRotationsPerSecond);
  }
}
