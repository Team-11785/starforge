package org.team11785.starforge.mechanism.steptest;

import org.wpilib.command2.Command;
import org.wpilib.system.Timer;

/** Holds the step test's start value long enough for the mechanism to settle there. */
public class HoldStepStart extends Command {
  private final StepTestable mechanism;
  private final StepTestCriteria criteria;
  private final Timer timer = new Timer();

  public HoldStepStart(StepTestable mechanism, StepTestCriteria criteria) {
    this.mechanism = mechanism;
    this.criteria = criteria;
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    mechanism.holdStepValue(criteria.startValue());
    timer.restart();
  }

  @Override
  public boolean isFinished() {
    return timer.hasElapsed(criteria.holdSeconds());
  }
}
