package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.hardware.TalonFX;

/** Sets a Talon FX's position, in mechanism rotations. */
public class TalonFXPositionAttempt implements PhoenixAttempt {
  private final TalonFX talon;
  private final double mechanismRotations;

  public TalonFXPositionAttempt(TalonFX talon, double mechanismRotations) {
    this.talon = talon;
    this.mechanismRotations = mechanismRotations;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return talon.setPosition(mechanismRotations, timeoutSeconds);
  }
}
