package org.team11785.starforge.feedback;

/**
 * A subsystem's request to show one feedback state. Calling {@link #setActive} every loop is the
 * normal use; {@link #activateFor} shows the state for a fixed time.
 */
public interface FeedbackRequest {
  /** Active with no expiry while {@code active} is true. Allocates nothing. */
  void setActive(boolean active);

  /** Active until {@code seconds} from now, then inactive on its own. */
  void activateFor(double seconds);

  void clear();

  boolean isActive();
}
