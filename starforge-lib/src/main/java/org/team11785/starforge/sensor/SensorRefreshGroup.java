package org.team11785.starforge.sensor;

import java.util.ArrayList;
import java.util.List;

/**
 * Every Systemcore-side sensor of a robot, refreshed together. Call {@link #refreshAll()} once per
 * loop at the top of {@code robotPeriodic}, before the scheduler, so every subsystem and command
 * sees the same reading. Sensors refresh in the order they were added.
 */
public class SensorRefreshGroup {
  private final List<SensorRefresh> sensors = new ArrayList<>();

  /** Adds a sensor; returns it so construction and registration read as one line. */
  public <T extends SensorRefresh> T add(T sensor) {
    sensors.add(sensor);
    return sensor;
  }

  public void refreshAll() {
    for (int index = 0; index < sensors.size(); index++) {
      sensors.get(index).refresh();
    }
  }
}
