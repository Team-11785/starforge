package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.controls.ControlRequest;
import com.ctre.phoenix6.controls.MotionMagicVoltage;

/** Motion Magic with a trapezoid (jerk-limited when jerk is set). */
public class MotionMagicTrapezoidRequest implements MotionMagicRequest {
  private final MotionMagicVoltage request;

  public MotionMagicTrapezoidRequest(boolean useFoc) {
    request = new MotionMagicVoltage(0.0).withEnableFOC(useFoc);
  }

  @Override
  public ControlRequest toward(double mechanismRotations, int slot) {
    return request.withPosition(mechanismRotations).withSlot(slot);
  }
}
