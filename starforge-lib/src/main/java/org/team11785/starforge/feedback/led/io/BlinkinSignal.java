package org.team11785.starforge.feedback.led.io;

/** The PWM output a Blinkin reads, as a motor-controller value in [-1, 1]. */
public interface BlinkinSignal {
  void setPwmValue(double value);
}
