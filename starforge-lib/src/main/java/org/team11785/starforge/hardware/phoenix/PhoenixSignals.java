package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import java.util.Arrays;

/**
 * Every Phoenix status signal the robot reads, so they can be refreshed with one CAN call per bus
 * at the start of each loop instead of one call per device. IO constructors register their signals;
 * the robot calls {@link #refreshAll()} once per loop, before the scheduler runs.
 */
public class PhoenixSignals {
  private PhoenixSignalGroup[] groups = new PhoenixSignalGroup[0];

  public void register(String busName, BaseStatusSignal... signals) {
    groupFor(busName).add(signals);
  }

  public void refreshAll() {
    for (PhoenixSignalGroup group : groups) {
      group.refresh();
    }
  }

  private PhoenixSignalGroup groupFor(String busName) {
    for (PhoenixSignalGroup group : groups) {
      if (group.isOnBus(busName)) {
        return group;
      }
    }
    PhoenixSignalGroup group = new PhoenixSignalGroup(busName);
    groups = Arrays.copyOf(groups, groups.length + 1);
    groups[groups.length - 1] = group;
    return group;
  }
}
