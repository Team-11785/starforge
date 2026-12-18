package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.InputsLog;

/**
 * Alert counts read once per loop and logged as inputs. NetworkTables alert arrays are not part of
 * AdvantageKit's replay, so without this the error and "robot ready" LEDs could differ in replay.
 * {@link RobotStatusLeds} updates it before the statuses read it; {@link
 * AdvantageKitStatusInputs#alerts} builds the robot's.
 */
public class LoggedAlertCounts implements AlertCounts {
  private final AlertCounts source;
  private final AlertCountInputs inputs;
  private final InputsLog log;

  public LoggedAlertCounts(AlertCounts source, AlertCountInputs inputs, InputsLog log) {
    this.source = source;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void update() {
    source.update();
    inputs.errors = source.activeErrors();
    inputs.warnings = source.activeWarnings();
    log.process();
  }

  @Override
  public int activeErrors() {
    return inputs.errors;
  }

  @Override
  public int activeWarnings() {
    return inputs.warnings;
  }
}
