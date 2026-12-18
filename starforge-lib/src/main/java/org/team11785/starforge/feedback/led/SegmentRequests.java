package org.team11785.starforge.feedback.led;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.feedback.PriorityRequest;
import org.team11785.starforge.feedback.RequestArbitration;
import org.team11785.starforge.feedback.led.pattern.LedPixels;

/** One segment's requests, its last choice, and its pixel copy for the log. */
final class SegmentRequests {
  private static final double MICROSECONDS_PER_SECOND = 1_000_000.0;

  private final LedSegment segment;
  private final List<PriorityRequest<LedState>> requests = new ArrayList<>();
  private final int[] loggedPixels;
  private LedState shownState;
  private long shownSinceMicroseconds;

  SegmentRequests(LedSegment segment) {
    this.segment = segment;
    loggedPixels = new int[segment.length()];
  }

  LedSegment segment() {
    return segment;
  }

  void add(PriorityRequest<LedState> request) {
    requests.add(request);
  }

  /** Picks the winner, renders it, and returns whether the shown state changed. */
  boolean pickAndRender(LedState idleState, LedPixels pixels, long nowMicroseconds) {
    PriorityRequest<LedState> winner = RequestArbitration.pickActive(requests, nowMicroseconds);
    LedState chosen = winner == null ? idleState : winner.state();
    boolean changed = chosen != shownState;
    shownSinceMicroseconds = startOf(winner, changed, nowMicroseconds);
    shownState = chosen;
    chosen
        .pattern()
        .render(pixels, segment.firstIndex(), segment.length(), secondsShown(nowMicroseconds));
    pixels.copyRange(segment.firstIndex(), segment.length(), loggedPixels);
    return changed;
  }

  private long startOf(PriorityRequest<LedState> winner, boolean changed, long nowMicroseconds) {
    if (winner != null) {
      return winner.activation().startMicroseconds();
    }
    return changed ? nowMicroseconds : shownSinceMicroseconds;
  }

  LedState shownState() {
    return shownState;
  }

  double secondsShown(long nowMicroseconds) {
    return (nowMicroseconds - shownSinceMicroseconds) / MICROSECONDS_PER_SECOND;
  }

  int[] loggedPixels() {
    return loggedPixels;
  }
}
