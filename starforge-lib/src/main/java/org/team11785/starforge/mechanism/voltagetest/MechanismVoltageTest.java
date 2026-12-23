package org.team11785.starforge.mechanism.voltagetest;

import org.wpilib.command2.SequentialCommandGroup;

/**
 * Measures any mechanism's feedforward: a ramp and a step forward, then back. Hold it on a button,
 * so letting go stops the mechanism, then run {@code starforge fit <log> --mechanism <Name>}.
 */
public class MechanismVoltageTest extends SequentialCommandGroup {
  private final VoltageTestable mechanism;
  private final VoltageTestSettings settings;

  /** Both directions. Use {@link TestDirection} arguments for a flywheel that must not reverse. */
  public MechanismVoltageTest(VoltageTestable mechanism, VoltageTestSettings settings) {
    this(mechanism, settings, TestDirection.values());
  }

  public MechanismVoltageTest(
      VoltageTestable mechanism, VoltageTestSettings settings, TestDirection... directions) {
    this.mechanism = mechanism;
    this.settings = settings;
    addPasses(new VoltageRamp(settings.rampVoltsPerSecond()), directions);
    addPasses(new VoltageStep(settings.stepVolts()), directions);
  }

  private void addPasses(VoltageShape shape, TestDirection... directions) {
    for (TestDirection direction : directions) {
      addCommands(
          new MoveToTestStart(mechanism, direction, settings.endMargin()),
          new RunVoltagePass(mechanism, new VoltagePass(mechanism, shape, direction, settings)));
    }
  }
}
