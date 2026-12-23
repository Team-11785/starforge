package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.model.PositionFeedforward;
import org.team11785.starforge.mechanism.sim.ExponentialSetpoints;

/**
 * Picks the Spark position control for a profile shape, matching {@link SparkFeedforwardPlacement}.
 */
public final class SparkPositionControls {
  private SparkPositionControls() {}

  /**
   * @param feedforward the model feedforward, used only by the Systemcore-side profile
   */
  public static SparkPositionControl forMotion(
      MotionConstraints motion,
      SparkSetpointSink sink,
      LiveGains gains,
      PositionFeedforward feedforward,
      SparkSettings settings) {
    return switch (motion.shape()) {
      case TRAPEZOID -> new MaxMotionPositionControl(sink);
      case EXPONENTIAL ->
          new RioProfiledSparkPositionControl(
              sink,
              new ExponentialSetpoints(gains, settings.nominalVolts()),
              feedforward,
              settings.loopPeriodSeconds());
    };
  }
}
