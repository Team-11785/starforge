package org.team11785.starforge.sensor.distance;

import org.team11785.starforge.sensor.InputsLog;
import org.team11785.starforge.sensor.SensorRefresh;

/**
 * A distance sensor's IO, its inputs and their log together. Add it to the robot's {@code
 * SensorRefreshGroup} so it is read once per loop; everything else only reads the getters.
 */
public class DistanceSensor implements SensorRefresh {
  private final DistanceSensorIO io;
  private final DistanceSensorIOInputs inputs;
  private final InputsLog log;

  /**
   * @param inputs a {@code DistanceSensorIOInputsAutoLogged} on the robot, the plain class in tests
   * @param log logs {@code inputs} (an {@code AdvantageKitInputsLog} over the same object)
   */
  public DistanceSensor(DistanceSensorIO io, DistanceSensorIOInputs inputs, InputsLog log) {
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void refresh() {
    io.updateInputs(inputs);
    log.process();
  }

  public double distanceMeters() {
    return inputs.distanceMeters;
  }

  public boolean valid() {
    return inputs.valid;
  }

  public boolean connected() {
    return inputs.connected;
  }
}
