package org.team11785.starforge.feedback.rumble;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.PriorityRequest;

/**
 * The rumble arbiter for one controller. Create requests at startup, call {@link #update()} once
 * per loop. A request whose timed pattern has played out stops competing even while still set, so
 * {@code setActive(hasPiece)} pulses once when the piece arrives. Writes the output only on change.
 */
public class RumbleStatus {
  private static final double NO_RUMBLE = 0;

  private final List<PriorityRequest<RumbleState>> requests = new ArrayList<>();
  private final RumbleOutput output;
  private final RumbleRecorder recorder;
  private final MicrosecondClock clock;
  private double lastStrength = Double.NaN;
  private RumbleState shownState;

  public RumbleStatus(RumbleOutput output, RumbleRecorder recorder, MicrosecondClock clock) {
    this.output = output;
    this.recorder = recorder;
    this.clock = clock;
  }

  public FeedbackRequest request(RumbleState state) {
    PriorityRequest<RumbleState> request = new PriorityRequest<>(state, clock);
    requests.add(request);
    return request;
  }

  public void update() {
    long nowMicroseconds = clock.nowMicroseconds();
    PriorityRequest<RumbleState> winner = pickPlaying(nowMicroseconds);
    shownState = winner == null ? null : winner.state();
    double strength = strengthOf(winner, nowMicroseconds);
    writeIfChanged(strength);
    recorder.record(shownState, strength);
  }

  /** The state rumbling now, or null. */
  public RumbleState shownState() {
    return shownState;
  }

  private PriorityRequest<RumbleState> pickPlaying(long nowMicroseconds) {
    PriorityRequest<RumbleState> winner = null;
    for (int index = 0; index < requests.size(); index++) {
      PriorityRequest<RumbleState> candidate = requests.get(index);
      if (isPlaying(candidate, nowMicroseconds) && candidate.beats(winner)) {
        winner = candidate;
      }
    }
    return winner;
  }

  private static boolean isPlaying(PriorityRequest<RumbleState> request, long nowMicroseconds) {
    if (!request.activation().isActiveAt(nowMicroseconds)) {
      return false;
    }
    double seconds = request.activation().secondsSinceStart(nowMicroseconds);
    return !request.state().pattern().isFinishedAt(seconds);
  }

  private static double strengthOf(PriorityRequest<RumbleState> winner, long nowMicroseconds) {
    if (winner == null) {
      return NO_RUMBLE;
    }
    double seconds = winner.activation().secondsSinceStart(nowMicroseconds);
    return winner.state().pattern().strengthAt(seconds);
  }

  private void writeIfChanged(double strength) {
    if (strength != lastStrength) {
      output.setRumble(strength, strength);
      lastStrength = strength;
    }
  }
}
