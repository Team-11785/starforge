package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.YawRateSource;

/**
 * A frame taken while the robot spins fast is smeared, and MegaTag2's heading is from a moment
 * other than the image. Uses the yaw rate now, which is close enough to the rate at the frame.
 */
public class YawRateRule implements RejectionRule {
  private final YawRateSource yawRate;
  private final double maxYawRateRadPerSec;

  public YawRateRule(YawRateSource yawRate, double maxYawRateRadPerSec) {
    this.yawRate = yawRate;
    this.maxYawRateRadPerSec = maxYawRateRadPerSec;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    return Math.abs(yawRate.yawRateRadPerSec()) > maxYawRateRadPerSec;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.SPINNING_TOO_FAST;
  }
}
