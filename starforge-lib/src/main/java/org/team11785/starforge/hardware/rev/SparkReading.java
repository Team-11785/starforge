package org.team11785.starforge.hardware.rev;

/** One Spark value read off the CAN cache, and whether that read succeeded. */
public interface SparkReading {
  double read();

  /** Whether the last {@link #read()} came back without a REVLib error. */
  boolean lastReadOk();
}
