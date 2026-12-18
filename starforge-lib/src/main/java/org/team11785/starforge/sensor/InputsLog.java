package org.team11785.starforge.sensor;

/**
 * Logs a sensor's freshly read inputs, and in replay fills them from the log instead. Called right
 * after the IO's {@code updateInputs}.
 */
public interface InputsLog {
  void process();
}
