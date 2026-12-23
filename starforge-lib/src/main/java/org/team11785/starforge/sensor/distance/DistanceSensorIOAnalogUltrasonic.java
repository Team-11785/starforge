package org.team11785.starforge.sensor.distance;

import org.wpilib.hardware.discrete.AnalogInput;

/** An analog ultrasonic (MaxBotix style) on a Systemcore analog input. */
public class DistanceSensorIOAnalogUltrasonic implements DistanceSensorIO {
  private final AnalogInput input;
  private final AnalogUltrasonicReading reading;

  public DistanceSensorIOAnalogUltrasonic(AnalogUltrasonicConfig config) {
    input = new AnalogInput(config.channel());
    reading = new AnalogUltrasonicReading(config);
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    reading.fill(inputs, input.getVoltage());
  }
}
