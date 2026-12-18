package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import java.util.Arrays;

/** The registered signals of one CAN bus. Phoenix refreshes signals together only per bus. */
public class PhoenixSignalGroup {
  private final String busName;
  private BaseStatusSignal[] signals = new BaseStatusSignal[0];

  public PhoenixSignalGroup(String busName) {
    this.busName = busName;
  }

  public boolean isOnBus(String name) {
    return busName.equals(name);
  }

  public void add(BaseStatusSignal... newSignals) {
    int oldLength = signals.length;
    signals = Arrays.copyOf(signals, oldLength + newSignals.length);
    System.arraycopy(newSignals, 0, signals, oldLength, newSignals.length);
  }

  public void refresh() {
    if (signals.length > 0) {
      BaseStatusSignal.refreshAll(signals);
    }
  }
}
