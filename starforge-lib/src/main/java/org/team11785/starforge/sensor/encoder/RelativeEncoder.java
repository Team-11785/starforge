package org.team11785.starforge.sensor.encoder;

import org.team11785.starforge.sensor.InputsLog;
import org.team11785.starforge.sensor.SensorRefresh;

/** A relative encoder's IO, inputs and log together, refreshed once per loop. */
public class RelativeEncoder implements SensorRefresh {
  private final RelativeEncoderIO io;
  private final RelativeEncoderIOInputs inputs;
  private final InputsLog log;

  public RelativeEncoder(RelativeEncoderIO io, RelativeEncoderIOInputs inputs, InputsLog log) {
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void refresh() {
    io.updateInputs(inputs);
    log.process();
  }

  public void resetPosition(double position) {
    io.resetPosition(position);
  }

  public double position() {
    return inputs.position;
  }

  public double velocity() {
    return inputs.velocity;
  }
}
