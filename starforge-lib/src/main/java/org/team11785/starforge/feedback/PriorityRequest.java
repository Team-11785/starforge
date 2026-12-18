package org.team11785.starforge.feedback;

import org.team11785.starforge.diagnostics.MicrosecondClock;

/** A request for one state, as an arbiter stores it. Created once at startup, reused forever. */
public final class PriorityRequest<S extends Prioritized> implements FeedbackRequest {
  private final S state;
  private final FeedbackActivation activation;

  public PriorityRequest(S state, MicrosecondClock clock) {
    this.state = state;
    this.activation = new FeedbackActivation(clock);
  }

  public S state() {
    return state;
  }

  public FeedbackActivation activation() {
    return activation;
  }

  @Override
  public void setActive(boolean active) {
    activation.setActive(active);
  }

  @Override
  public void activateFor(double seconds) {
    activation.activateFor(seconds);
  }

  @Override
  public void clear() {
    activation.clear();
  }

  @Override
  public boolean isActive() {
    return activation.isActive();
  }

  /** Higher priority wins; between equal priorities the one activated later wins. */
  public boolean beats(PriorityRequest<S> other) {
    if (other == null) {
      return true;
    }
    int myPriority = state.priority();
    int otherPriority = other.state.priority();
    if (myPriority != otherPriority) {
      return myPriority > otherPriority;
    }
    return activation.startMicroseconds() > other.activation.startMicroseconds();
  }
}
