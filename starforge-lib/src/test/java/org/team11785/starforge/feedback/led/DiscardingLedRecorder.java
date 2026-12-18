package org.team11785.starforge.feedback.led;

/** A recorder that keeps nothing, for tests that only look at the IO. */
public class DiscardingLedRecorder implements LedStatusRecorder {
  @Override
  public void record(int segmentIndex, LedState state, int[] segmentPixels) {}
}
