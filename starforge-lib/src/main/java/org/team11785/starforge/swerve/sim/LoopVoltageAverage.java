package org.team11785.starforge.swerve.sim;

/**
 * The time-weighted average of a voltage that changes during one robot loop, such as a motor
 * controller's output at every physics sub-tick. {@link #takeLoopAverage()} hands out the loop's
 * average and starts the next loop; a loop with no samples repeats the previous average.
 */
public class LoopVoltageAverage {
  private double voltSeconds = 0.0;
  private double seconds = 0.0;
  private double lastAverageVolts = 0.0;

  public void add(double volts, double durationSeconds) {
    voltSeconds += volts * durationSeconds;
    seconds += durationSeconds;
  }

  public double takeLoopAverage() {
    if (seconds > 0.0) {
      lastAverageVolts = voltSeconds / seconds;
    }
    voltSeconds = 0.0;
    seconds = 0.0;
    return lastAverageVolts;
  }
}
