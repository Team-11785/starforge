package org.team11785.starforge.mechanism.steptest;

import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;

/**
 * The scored step test for any mechanism: hold the start value, step, grade. Results land under
 * {@code <Name>/StepTest/} and on the console as PASS or FAIL.
 */
public class MechanismStepTest extends SequentialCommandGroup {
  public MechanismStepTest(StepTestable mechanism, StepTestCriteria criteria) {
    addCommands(
        new HoldStepStart(mechanism, criteria), new MeasureStepResponse(mechanism, criteria));
  }
}
