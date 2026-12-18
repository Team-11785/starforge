package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.InputsLog;

/** Logs nothing and replays nothing: what reading the hardware directly amounts to. */
final class PassThroughLog implements InputsLog {
  @Override
  public void process() {}
}
