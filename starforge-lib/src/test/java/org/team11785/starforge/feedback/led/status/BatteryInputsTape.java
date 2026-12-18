package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.InputsLog;

/**
 * Stands in for AdvantageKit's inputs log: recording, it keeps each loop's battery inputs;
 * replaying, it overwrites the freshly read inputs with the recorded ones, as replay does.
 */
final class BatteryInputsTape implements InputsLog {
  private final BatteryInputs inputs;
  private final double[] volts;
  private final boolean[] brownedOut;
  private final boolean replaying;
  private int loop = 0;

  private BatteryInputsTape(
      BatteryInputs inputs, double[] volts, boolean[] brownedOut, boolean replaying) {
    this.inputs = inputs;
    this.volts = volts;
    this.brownedOut = brownedOut;
    this.replaying = replaying;
  }

  static BatteryInputsTape recording(BatteryInputs inputs, int loops) {
    return new BatteryInputsTape(inputs, new double[loops], new boolean[loops], false);
  }

  BatteryInputsTape replayInto(BatteryInputs replayInputs) {
    return new BatteryInputsTape(replayInputs, volts.clone(), brownedOut.clone(), true);
  }

  @Override
  public void process() {
    if (replaying) {
      inputs.volts = volts[loop];
      inputs.brownedOut = brownedOut[loop];
    } else {
      volts[loop] = inputs.volts;
      brownedOut[loop] = inputs.brownedOut;
    }
    loop++;
  }
}
