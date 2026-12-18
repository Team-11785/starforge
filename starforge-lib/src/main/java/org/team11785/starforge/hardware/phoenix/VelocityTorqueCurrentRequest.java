package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.VelocityTorqueCurrentFOC;

/** Velocity closed loop with torque-current output; gains are in amps (Phoenix Pro). */
public class VelocityTorqueCurrentRequest implements VelocityRequest {
  private final VelocityTorqueCurrentFOC request = new VelocityTorqueCurrentFOC(0.0);

  @Override
  public ControlRequest at(double mechanismRotationsPerSecond) {
    return request.withVelocity(mechanismRotationsPerSecond);
  }
}
