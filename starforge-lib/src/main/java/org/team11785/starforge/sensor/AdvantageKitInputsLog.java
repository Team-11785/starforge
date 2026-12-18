package org.team11785.starforge.sensor;

import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.inputs.LoggableInputs;

/**
 * Logs one sensor's {@code @AutoLog} inputs under a key; in replay it reads them back from the log.
 * Pass the same {@code ...AutoLogged} object the sensor's IO fills.
 */
public class AdvantageKitInputsLog implements InputsLog {
  private final String key;
  private final LoggableInputs inputs;

  public AdvantageKitInputsLog(String key, LoggableInputs inputs) {
    this.key = key;
    this.inputs = inputs;
  }

  @Override
  public void process() {
    Logger.processInputs(key, inputs);
  }
}
