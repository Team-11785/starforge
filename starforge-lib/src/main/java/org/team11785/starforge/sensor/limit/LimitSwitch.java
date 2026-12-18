package org.team11785.starforge.sensor.limit;

import org.team11785.starforge.sensor.InputsLog;
import org.team11785.starforge.sensor.SensorRefresh;

/** A limit switch's IO, inputs and log together, refreshed once per loop. */
public class LimitSwitch implements SensorRefresh {
  private final LimitSwitchIO io;
  private final LimitSwitchIOInputs inputs;
  private final InputsLog log;

  public LimitSwitch(LimitSwitchIO io, LimitSwitchIOInputs inputs, InputsLog log) {
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void refresh() {
    io.updateInputs(inputs);
    log.process();
  }

  public boolean pressed() {
    return inputs.pressed;
  }
}
