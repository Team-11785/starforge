package org.team11785.starforge.hardware.phoenix;

import org.team11785.starforge.mechanism.config.ProfileShape;

/** Picks the Motion Magic request for a profile shape. */
public final class MotionMagicRequests {
  private MotionMagicRequests() {}

  public static MotionMagicRequest forShape(ProfileShape shape, boolean useFoc) {
    return switch (shape) {
      case TRAPEZOID -> new MotionMagicTrapezoidRequest(useFoc);
      case EXPONENTIAL -> new MotionMagicExpoRequest(useFoc);
    };
  }
}
