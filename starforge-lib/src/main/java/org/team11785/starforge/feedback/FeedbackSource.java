package org.team11785.starforge.feedback;

/**
 * Something that sets its own requests from robot state once per loop, before the arbiter picks.
 */
public interface FeedbackSource {
  void update();
}
