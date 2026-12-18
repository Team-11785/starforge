package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.VisionClock;

/**
 * The pose estimator only keeps a short odometry history (1.5 s in WPILib); an older frame lands
 * outside it and a stuck camera repeats an old one.
 */
public class StaleRule implements RejectionRule {
  private final VisionClock clock;
  private final double maxAgeSeconds;

  public StaleRule(VisionClock clock, double maxAgeSeconds) {
    this.clock = clock;
    this.maxAgeSeconds = maxAgeSeconds;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    return clock.nowSeconds() - observation.timestampSeconds() > maxAgeSeconds;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.STALE;
  }
}
