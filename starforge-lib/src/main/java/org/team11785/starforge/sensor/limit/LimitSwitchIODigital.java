package org.team11785.starforge.sensor.limit;

import edu.wpi.first.wpilibj.DigitalInput;

/** A limit switch or hall-effect sensor on a roboRIO DIO, normally open or normally closed. */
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
