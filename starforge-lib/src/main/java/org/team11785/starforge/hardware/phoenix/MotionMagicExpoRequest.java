package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.MotionMagicExpoVoltage;

/** Motion Magic Expo: the profile follows the mechanism's kV/kA model. */
public class MotionMagicExpoRequest implements MotionMagicRequest {
  private final MotionMagicExpoVoltage request;

  public MotionMagicExpoRequest(boolean useFoc) {
    request = new MotionMagicExpoVoltage(0.0).withEnableFOC(useFoc);
  }

  @Override
  public ControlRequest toward(double mechanismRotations, int slot) {
    return request.withPosition(mechanismRotations).withSlot(slot);
  }
}
