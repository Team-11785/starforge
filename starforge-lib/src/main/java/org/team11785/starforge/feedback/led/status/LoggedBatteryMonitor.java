package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.InputsLog;

/**
 * The battery read once per loop and logged as inputs, so replay shows the battery states the robot
 * showed. {@link RobotStatusLeds} updates it before the battery status reads it; {@link
 * AdvantageKitStatusInputs#battery()} builds the robot's.
 */
public class LoggedBatteryMonitor implements BatteryMonitor {
  private final BatteryIO io;
  private final BatteryInputs inputs;
  private final InputsLog log;

  public LoggedBatteryMonitor(BatteryIO io, BatteryInputs inputs, InputsLog log) {
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void update() {
    io.updateInputs(inputs);
    log.process();
  }

  @Override
  public double voltage() {
    return inputs.volts;
  }

  @Override
  public boolean isBrownedOut() {
    return inputs.brownedOut;
  }
}
