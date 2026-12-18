package org.team11785.starforge.feedback.led;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;
import org.team11785.starforge.feedback.PriorityRequest;
import org.team11785.starforge.feedback.led.pattern.LedPixels;

/**
 * The LED arbiter. Create requests at startup with {@link #request}, hand them to subsystems, and
 * call {@link #update()} once per loop. Each segment shows its highest-priority active request, or
 * the idle state when none is active. Allocates nothing per loop.
 */
public class LedStatus {
  private final List<SegmentRequests> segments = new ArrayList<>();
  private final List<FeedbackSource> sources = new ArrayList<>();
  private final LedPixels pixels;
  private final LedFrame frame;
  private final LedState idleState;
  private final LedIO io;
  private final LedStatusRecorder recorder;
  private final MicrosecondClock clock;

  public LedStatus(
      int stripLength,
      List<LedSegment> segmentLayout,
      LedState idleState,
      LedIO io,
      LedStatusRecorder recorder,
      MicrosecondClock clock) {
    SegmentLayoutCheck.requireFitsWithoutOverlap(stripLength, segmentLayout);
    List<LedSegment> layout = List.copyOf(segmentLayout);
    for (LedSegment segment : layout) {
      segments.add(new SegmentRequests(segment));
    }
    this.pixels = new LedPixels(stripLength);
    this.frame = new LedFrame(pixels, layout);
    this.idleState = idleState;
    this.io = io;
    this.recorder = recorder;
    this.clock = clock;
  }

  /** A request for {@code state} on the given segments, or on every segment when none is given. */
  public FeedbackRequest request(LedState state, LedSegment... targets) {
    PriorityRequest<LedState> request = new PriorityRequest<>(state, clock);
    if (targets.length == 0) {
      addToAllSegments(request);
    } else {
      addToSegments(request, targets);
    }
    return request;
  }

  /** A source that sets its own requests; updated at the start of every {@link #update()}. */
  public void addSource(FeedbackSource source) {
    sources.add(source);
  }

  public void update() {
    updateSources();
    long nowMicroseconds = clock.nowMicroseconds();
    int count = segments.size();
    for (int index = 0; index < count; index++) {
      updateSegment(index, nowMicroseconds);
    }
    io.show(frame);
  }

  public LedState shownState(LedSegment segment) {
    return segments.get(indexOf(segment)).shownState();
  }

  public LedPixels pixels() {
    return pixels;
  }

  private void updateSources() {
    int count = sources.size();
    for (int index = 0; index < count; index++) {
      sources.get(index).update();
    }
  }

  private void updateSegment(int index, long nowMicroseconds) {
    SegmentRequests segment = segments.get(index);
    boolean changed = segment.pickAndRender(idleState, pixels, nowMicroseconds);
    LedState shown = segment.shownState();
    frame.setSegment(index, shown, segment.secondsShown(nowMicroseconds), changed);
    recorder.record(index, shown, segment.loggedPixels());
  }

  private void addToAllSegments(PriorityRequest<LedState> request) {
    for (SegmentRequests segment : segments) {
      segment.add(request);
    }
  }

  private void addToSegments(PriorityRequest<LedState> request, LedSegment[] targets) {
    for (LedSegment target : targets) {
      segments.get(indexOf(target)).add(request);
    }
  }

  private int indexOf(LedSegment target) {
    for (int index = 0; index < segments.size(); index++) {
      if (segments.get(index).segment().equals(target)) {
        return index;
      }
    }
    throw new IllegalArgumentException("not a segment of this strip: " + target);
  }
}
