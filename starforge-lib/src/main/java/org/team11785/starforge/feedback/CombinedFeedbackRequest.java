package org.team11785.starforge.feedback;

/** One request that drives several, for example an LED state and a rumble from one event. */
public final class CombinedFeedbackRequest implements FeedbackRequest {
  private final FeedbackRequest[] parts;

  public CombinedFeedbackRequest(FeedbackRequest... parts) {
    this.parts = parts.clone();
  }

  @Override
  public void setActive(boolean active) {
    for (FeedbackRequest part : parts) {
      part.setActive(active);
    }
  }

  @Override
  public void activateFor(double seconds) {
    for (FeedbackRequest part : parts) {
      part.activateFor(seconds);
    }
  }

  @Override
  public void clear() {
    for (FeedbackRequest part : parts) {
      part.clear();
    }
  }

  @Override
  public boolean isActive() {
    for (FeedbackRequest part : parts) {
      if (part.isActive()) {
        return true;
      }
    }
    return false;
  }
}
