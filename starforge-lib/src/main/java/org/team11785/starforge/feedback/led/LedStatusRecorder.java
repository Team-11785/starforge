package org.team11785.starforge.feedback.led;

/** Where the chosen state of each segment is recorded, so the log shows what the drivers saw. */
public interface LedStatusRecorder {
  /** {@code segmentPixels} is reused by the caller; copy it to keep it. */
  void record(int segmentIndex, LedState state, int[] segmentPixels);
}
