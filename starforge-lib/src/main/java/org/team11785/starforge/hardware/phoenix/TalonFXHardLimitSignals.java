package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.hardware.TalonFX;

/**
 * A Talon's forward and reverse hard-limit faults, registered for the shared once-per-loop refresh.
 * The fault is the asserted state after the normally-open/closed type is applied, so it reads the
 * same for every source (Talon pin, CANdi, CANcoder, CANrange).
 */
public class TalonFXHardLimitSignals implements HardLimitState {
  private final StatusSignal<Boolean> forward;
  private final StatusSignal<Boolean> reverse;

  TalonFXHardLimitSignals(TalonFX talon, String busName, PhoenixContext phoenix) {
    forward = talon.getFault_ForwardHardLimit();
    reverse = talon.getFault_ReverseHardLimit();
    BaseStatusSignal.setUpdateFrequencyForAll(
        phoenix.settings().controlSignalHz(), forward, reverse);
    phoenix.signals().register(busName, forward, reverse);
  }

  @Override
  public boolean forwardAsserted() {
    return forward.getValue();
  }

  @Override
  public boolean reverseAsserted() {
    return reverse.getValue();
  }
}
