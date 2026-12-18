package org.team11785.starforge.mechanism.flywheel;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIO;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOInputsAutoLogged;
import org.team11785.starforge.mechanism.steptest.StepTestable;

/** A flywheel held at a target speed. */
public class Flywheel extends SubsystemBase implements StepTestable {
  private static final double STOPPED = 0.0;

  private final FlywheelConfig config;
  private final FlywheelIO io;
  private final FlywheelIOInputsAutoLogged inputs = new FlywheelIOInputsAutoLogged();
  private final String goalKey;
  private final String atGoalKey;
  private double goalRadiansPerSecond = STOPPED;

  public Flywheel(FlywheelConfig config, FlywheelIO io) {
    super(config.name());
    this.config = config;
    this.io = io;
    goalKey = config.name() + "/GoalRadiansPerSecond";
    atGoalKey = config.name() + "/AtGoal";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    Logger.recordOutput(goalKey, goalRadiansPerSecond);
    Logger.recordOutput(atGoalKey, atGoal());
  }

  public void setGoalVelocity(double radiansPerSecond) {
    goalRadiansPerSecond = radiansPerSecond;
    io.runVelocity(radiansPerSecond);
  }

  public void runVoltage(double volts) {
    io.runVoltage(volts);
  }

  public void stop() {
    goalRadiansPerSecond = STOPPED;
    io.stop();
  }

  public boolean atGoal() {
    return Math.abs(inputs.velocityRadiansPerSecond - goalRadiansPerSecond)
        <= config.toleranceRadiansPerSecond();
  }

  public double velocityRadiansPerSecond() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void holdStepValue(double radiansPerSecond) {
    setGoalVelocity(radiansPerSecond);
  }

  @Override
  public double measuredStepValue() {
    return velocityRadiansPerSecond();
  }
}
