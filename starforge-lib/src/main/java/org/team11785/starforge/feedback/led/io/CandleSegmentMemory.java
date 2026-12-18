package org.team11785.starforge.feedback.led.io;

/** What was last sent to one segment, so unchanged frames send nothing over CAN. */
final class CandleSegmentMemory {
  private static final int NOTHING_SENT = -1;

  private final int[] sentPixels;
  private int sentFilledCount = NOTHING_SENT;
  private boolean pixelsSent;

  CandleSegmentMemory(int length) {
    sentPixels = new int[length];
  }

  void forget() {
    sentFilledCount = NOTHING_SENT;
    pixelsSent = false;
  }

  boolean isFilledCountSent(int filledCount) {
    return sentFilledCount == filledCount;
  }

  void rememberFilledCount(int filledCount) {
    sentFilledCount = filledCount;
  }

  boolean hasSentPixels() {
    return pixelsSent;
  }

  int[] sentPixels() {
    return sentPixels;
  }

  void markPixelsSent() {
    pixelsSent = true;
  }
}
