package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.MotionConstraints;

/**
 * How a Spark mechanism runs a profiled move: MAXMotion on the Spark, or a profile advanced on the
 * Systemcore. The IO calls {@link #followLoop} from {@code updateInputs} every loop.
 */
public interface SparkPositionControl {
  /** Starts or retargets a move from where the mechanism is now. */
  void moveTo(double goal, double measuredPosition, double measuredVelocity, int slot);

  /** Keeps a running move going; {@code slot} is the gain slot for where the mechanism is. */
  void followLoop(double measuredPosition, int slot);

  /** Forgets the move; the IO has sent another request. */
  void halt();

  void useMotion(MotionConstraints constraints);
}
