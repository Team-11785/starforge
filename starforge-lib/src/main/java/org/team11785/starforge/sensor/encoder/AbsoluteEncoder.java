package org.team11785.starforge.sensor.encoder;

import org.team11785.starforge.sensor.InputsLog;
import org.team11785.starforge.sensor.SensorRefresh;

/**
 * An absolute encoder's IO, inputs and log together. Add it to the robot's {@code
 * SensorRefreshGroup}; everything else only reads the getters.
 */
public class AbsoluteEncoder implements SensorRefresh {
  private final AbsoluteEncoderIO io;
  private final AbsoluteEncoderIOInputs inputs;
  private final InputsLog log;

  /**
   * @param inputs an {@code AbsoluteEncoderIOInputsAutoLogged} on the robot, the plain class in
   *     tests
   * @param log logs {@code inputs}, usually under {@code <Name>/ExternalEncoder}
   */
  public AbsoluteEncoder(AbsoluteEncoderIO io, AbsoluteEncoderIOInputs inputs, InputsLog log) {
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void refresh() {
    io.updateInputs(inputs);
    log.process();
  }

  public double angleRadians() {
    return inputs.angleRadians;
  }

  public boolean connected() {
    return inputs.connected;
  }
}
