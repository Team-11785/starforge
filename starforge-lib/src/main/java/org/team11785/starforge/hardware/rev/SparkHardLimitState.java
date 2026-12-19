package org.team11785.starforge.hardware.rev;

import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkLimitSwitch;
import org.team11785.starforge.hardware.phoenix.HardLimitState;

/**
 * The leader Spark's data-port limit switches, read from its status 0 frame. {@code isPressed}
 * applies the configured normally-open/closed type, so pressed means asserted.
 */
public class SparkHardLimitState implements HardLimitState {
  private final SparkLimitSwitch forward;
  private final SparkLimitSwitch reverse;

  public SparkHardLimitState(SparkBase leader) {
    forward = leader.getForwardLimitSwitch();
    reverse = leader.getReverseLimitSwitch();
  }

  @Override
  public boolean forwardAsserted() {
    return forward.isPressed();
  }

  @Override
  public boolean reverseAsserted() {
    return reverse.isPressed();
  }
}
