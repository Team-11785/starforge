package org.team11785.starforge.sensor.distance;

import edu.wpi.first.wpilibj.AnalogInput;

/** An analog ultrasonic (MaxBotix style) on a roboRIO analog input. */
public class DistanceSensorIOAnalogUltrasonic implements DistanceSensorIO {
  private final AnalogInput input;
  private final AnalogUltrasonicReading reading;

  public DistanceSensorIOAnalogUltrasonic(AnalogUltrasonicConfig config) {
    input = new AnalogInput(config.channel());
    reading = new AnalogUltrasonicReading(config);
  }

  @Override
  public void updateInputs(DistanceSensorIOInputs inputs) {
    reading.fill(inputs, input.getAverageVoltage());
  }
}
