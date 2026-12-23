package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.FeedbackSource;

/**
 * The battery as the Systemcore sees it. {@link #update()} reads it for this loop and runs before
 * anything asks; a monitor that is not a logged input must not read hardware, or replay differs.
 */
public interface BatteryMonitor extends FeedbackSource {
  double voltage();

  boolean isBrownedOut();

  @Override
  default void update() {}
}
