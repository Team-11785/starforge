package org.team11785.starforge.feedback.led.io;

/** Remembers the last PWM value. */
class RecordingBlinkinSignal implements BlinkinSignal {
  double lastValue = Double.NaN;

  @Override
  public void setPwmValue(double value) {
    lastValue = value;
  }
}
