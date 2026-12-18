package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotionSwitchable;

/**
 * Switches a mechanism to another set of Motion Magic constraints (a slow, fast or algae profile)
 * and finishes at once. It does not require the mechanism, so the move in progress keeps running
 * and continues with the new limits.
 */
public class UseMotionConstraints extends Command {
  private final MotionSwitchable mechanism;
  private final MotionConstraints constraints;

  public UseMotionConstraints(MotionSwitchable mechanism, MotionConstraints constraints) {
    this.mechanism = mechanism;
    this.constraints = constraints;
  }

  @Override
  public void initialize() {
    mechanism.useMotion(constraints);
  }

  @Override
  public boolean isFinished() {
    return true;
  }

  @Override
  public boolean runsWhenDisabled() {
    return true;
  }
}
