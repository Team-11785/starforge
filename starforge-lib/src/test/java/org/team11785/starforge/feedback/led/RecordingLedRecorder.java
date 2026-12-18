package org.team11785.starforge.feedback.led;

/** Keeps the last state and first pixel recorded per segment. Allocates nothing per record. */
class RecordingLedRecorder implements LedStatusRecorder {
  private static final int MAX_SEGMENTS = 8;

  final LedState[] lastStates = new LedState[MAX_SEGMENTS];
  final int[] lastFirstPixels = new int[MAX_SEGMENTS];
  long records;

  @Override
  public void record(int segmentIndex, LedState state, int[] segmentPixels) {
    lastStates[segmentIndex] = state;
    lastFirstPixels[segmentIndex] = segmentPixels[0];
    records++;
  }
}
