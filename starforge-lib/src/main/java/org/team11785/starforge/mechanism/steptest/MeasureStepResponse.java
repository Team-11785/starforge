package org.team11785.starforge.mechanism.steptest;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.tuning.LinearError;
import org.team11785.starforge.tuning.StepResponse;
import org.team11785.starforge.tuning.StepResponseTracker;

/**
 * Steps the mechanism and grades the response at the loop rate. Logs setpoint and actual every loop
 * under {@code <Name>/StepTest/}, then the result and PASS/FAIL, which it also prints.
 */
public class MeasureStepResponse extends Command {
  private final StepTestable mechanism;
  private final StepTestCriteria criteria;
  private final Timer timer = new Timer();
  private final String setpointKey;
  private final String actualKey;
  private final String reachKey;
  private final String settleKey;
  private final String overshootKey;
  private final String passKey;
  private StepResponseTracker tracker;

  public MeasureStepResponse(StepTestable mechanism, StepTestCriteria criteria) {
    this.mechanism = mechanism;
    this.criteria = criteria;
    String prefix = mechanism.getName() + "/StepTest/";
    setpointKey = prefix + "Setpoint";
    actualKey = prefix + "Actual";
    reachKey = prefix + "ReachSeconds";
    settleKey = prefix + "SettleSeconds";
    overshootKey = prefix + "Overshoot";
    passKey = prefix + "Pass";
    tracker = newTracker();
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    tracker = newTracker();
    mechanism.holdStepValue(criteria.stepValue());
    timer.restart();
  }

  @Override
  public void execute() {
    double actual = mechanism.measuredStepValue();
    tracker.addSample(timer.get(), actual);
    Logger.recordOutput(setpointKey, criteria.stepValue());
    Logger.recordOutput(actualKey, actual);
  }

  @Override
  public boolean isFinished() {
    return timer.hasElapsed(criteria.measureSeconds());
  }

  @Override
  public void end(boolean interrupted) {
    StepResponse response = tracker.response();
    boolean passed = response.passes(criteria.maxSettleSeconds(), criteria.maxOvershoot());
    Logger.recordOutput(reachKey, response.reachSeconds());
    Logger.recordOutput(settleKey, response.settleSeconds());
    Logger.recordOutput(overshootKey, response.overshoot());
    Logger.recordOutput(passKey, passed);
    System.out.println(StepTestReport.describe(mechanism.getName(), response, passed));
  }

  private StepResponseTracker newTracker() {
    return new StepResponseTracker(
        criteria.startValue(), criteria.stepValue(), criteria.tolerance(), new LinearError());
  }
}
