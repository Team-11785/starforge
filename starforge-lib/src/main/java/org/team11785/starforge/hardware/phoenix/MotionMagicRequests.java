package org.team11785.starforge.hardware.phoenix;

import org.team11785.starforge.mechanism.config.ControlOutput;
import org.team11785.starforge.mechanism.config.ProfileShape;

/** Picks the Motion Magic request for a profile shape and closed-loop output. */
public final class MotionMagicRequests {
  private MotionMagicRequests() {}

  public static MotionMagicRequest forShape(
      ProfileShape shape, ControlOutput output, boolean useFoc) {
    return switch (output) {
      case VOLTAGE -> voltage(shape, useFoc);
      case TORQUE_CURRENT_FOC -> torqueCurrent(shape);
    };
  }

  private static MotionMagicRequest voltage(ProfileShape shape, boolean useFoc) {
    return switch (shape) {
      case TRAPEZOID -> new MotionMagicTrapezoidRequest(useFoc);
      case EXPONENTIAL -> new MotionMagicExpoRequest(useFoc);
    };
  }

  private static MotionMagicRequest torqueCurrent(ProfileShape shape) {
    return switch (shape) {
      case TRAPEZOID -> new MotionMagicTorqueCurrentRequest();
      case EXPONENTIAL -> new MotionMagicExpoTorqueCurrentRequest();
    };
  }
}
