package org.team11785.starforge.hardware.rev;

/** Returns a set value, and fails when told to. */
class ScriptedSparkReading implements SparkReading {
  double value = 0.0;
  boolean ok = true;

  @Override
  public double read() {
    return value;
  }

  @Override
  public boolean lastReadOk() {
    return ok;
  }
}
