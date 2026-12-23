package org.team11785.starforge.feedback.led.io;

import org.wpilib.drivers.motor.Spark;

/** A Blinkin on a Systemcore PWM port, driven as the Spark it emulates. */
public class SparkBlinkinSignal implements BlinkinSignal {
  private final Spark blinkin;

  public SparkBlinkinSignal(int pwmPort) {
    blinkin = new Spark(pwmPort);
  }

  @Override
  public void setPwmValue(double value) {
    blinkin.setThrottle(value);
  }
}
