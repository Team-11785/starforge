package org.team11785.starforge.feedback.led;

import java.util.List;
import org.team11785.starforge.feedback.led.pattern.LedPixels;

/**
 * What {@link LedStatus} chose this loop: the rendered pixels and, per segment, the winning state.
 * One instance is reused every loop; an {@link LedIO} reads it and must not keep it.
 */
public final class LedFrame {
  private final LedPixels pixels;
  private final List<LedSegment> segments;
  private final LedState[] states;
  private final double[] secondsInState;
  private final boolean[] stateChanged;

  LedFrame(LedPixels pixels, List<LedSegment> segments) {
    this.pixels = pixels;
    this.segments = segments;
    int count = segments.size();
    states = new LedState[count];
    secondsInState = new double[count];
    stateChanged = new boolean[count];
  }

  void setSegment(int segmentIndex, LedState state, double seconds, boolean changed) {
    states[segmentIndex] = state;
    secondsInState[segmentIndex] = seconds;
    stateChanged[segmentIndex] = changed;
  }

  public LedPixels pixels() {
    return pixels;
  }

  public int segmentCount() {
    return segments.size();
  }

  public LedSegment segment(int segmentIndex) {
    return segments.get(segmentIndex);
  }

  public LedState state(int segmentIndex) {
    return states[segmentIndex];
  }

  public double secondsInState(int segmentIndex) {
    return secondsInState[segmentIndex];
  }

  /** True on the first loop a segment shows a new state, and on the very first loop. */
  public boolean stateChanged(int segmentIndex) {
    return stateChanged[segmentIndex];
  }
}
