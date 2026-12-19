package org.team11785.starforge.hardware.rev;

import java.util.function.DoubleSupplier;

/**
 * An odometry sample of a Spark position for the odometry thread. A failed read repeats the last
 * good value: positions are cumulative, so the missed motion shows up in the next good sample
 * instead of a garbage value entering the pose.
 */
public class HeldSparkSample implements DoubleSupplier {
  private final SparkReading reading;
  private double lastGood = 0.0;

  public HeldSparkSample(SparkReading reading) {
    this.reading = reading;
  }

  @Override
  public double getAsDouble() {
    double value = reading.read();
    if (reading.lastReadOk()) {
      lastGood = value;
    }
    return lastGood;
  }
}
