package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.hardware.TalonFXS;

/** Sets a Talon FXS's position, in mechanism rotations. */
public class TalonFXSPositionAttempt implements PhoenixAttempt {
  private final TalonFXS talon;
  private final double mechanismRotations;

  public TalonFXSPositionAttempt(TalonFXS talon, double mechanismRotations) {
    this.talon = talon;
    this.mechanismRotations = mechanismRotations;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    return talon.setPosition(mechanismRotations, timeoutSeconds);
  }
}
