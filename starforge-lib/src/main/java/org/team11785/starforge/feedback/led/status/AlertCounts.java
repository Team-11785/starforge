package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackSource;

/**
 * How many WPILib alerts are active right now. {@link #update()} reads them for this loop and runs
 * before anything asks; wrap a source in {@link LoggedAlertCounts} so replay sees the same counts.
 */
public interface AlertCounts extends FeedbackSource {
  int activeErrors();

  int activeWarnings();

  @Override
  default void update() {}
}
