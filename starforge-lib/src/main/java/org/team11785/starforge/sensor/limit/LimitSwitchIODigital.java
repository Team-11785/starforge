package org.team11785.starforge.sensor.limit;

import org.wpilib.hardware.discrete.DigitalInput;

/** A limit switch or hall-effect sensor on a Systemcore DIO, normally open or normally closed. */
public class LimitSwitchIODigital implements LimitSwitchIO {
  private final DigitalInput input;
  private final LimitSwitchReading reading;

  public LimitSwitchIODigital(LimitSwitchConfig config) {
    input = new DigitalInput(config.channel());
    reading = new LimitSwitchReading(config);
  }

  @Override
  public void updateInputs(LimitSwitchIOInputs inputs) {
    reading.fill(inputs, input.get());
  }
}
