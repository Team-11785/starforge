package org.team11785.starforge.mechanism.flywheel;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.enable.DriverStationEnableState;
import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIO;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOInputsAutoLogged;
import org.team11785.starforge.mechanism.tunable.TunableGains;
import org.team11785.starforge.mechanism.voltagetest.VoltageTestable;
import org.wpilib.command2.SubsystemBase;

/**
 * A flywheel held at a target speed. On enable it stops until a command spins it. Running a voltage
 * clears the goal (logged as NaN, never at goal) because no speed is being chased.
 */
public class Flywheel extends SubsystemBase implements VoltageTestable {
  private static final double NO_POSITION = 0.0;
  private static final double STOPPED = 0.0;
  private static final double NO_GOAL = Double.NaN;

  private final FlywheelConfig config;
  private final FlywheelIO io;
  private final HoldOnEnable holdOnEnable;
  private final TunableGains gains;
  private final FlywheelIOInputsAutoLogged inputs = new FlywheelIOInputsAutoLogged();
  private final String goalKey;
  private final String atGoalKey;
  private double goalRadiansPerSecond = STOPPED;

  public Flywheel(FlywheelConfig config, FlywheelIO io) {
    this(config, io, new DriverStationEnableState(), TunableGains.fixed(config.gains()));
  }

  public Flywheel(
      FlywheelConfig config, FlywheelIO io, EnableState enableState, TunableGains gains) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.gains = gains;
    holdOnEnable = new HoldOnEnable(enableState);
    goalKey = config.name() + "/GoalRadiansPerSecond";
    atGoalKey = config.name() + "/AtGoal";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    if (holdOnEnable.shouldHold()) {
      stop();
    }
    if (gains.changed()) {
      io.useGains(gains.gains());
    }
    Logger.recordOutput(goalKey, goalRadiansPerSecond);
    Logger.recordOutput(atGoalKey, atGoal());
  }

  public void setGoalVelocity(double radiansPerSecond) {
    holdOnEnable.commanded();
    goalRadiansPerSecond = radiansPerSecond;
    io.runVelocity(radiansPerSecond);
  }

  @Override
  public void runVoltage(double volts) {
    holdOnEnable.commanded();
    goalRadiansPerSecond = NO_GOAL;
    io.runVoltage(volts);
  }

  @Override
  public void stop() {
    holdOnEnable.commanded();
    goalRadiansPerSecond = STOPPED;
    io.stop();
  }

  public boolean atGoal() {
    return Math.abs(inputs.velocityRadiansPerSecond - goalRadiansPerSecond)
        <= config.toleranceRadiansPerSecond();
  }

  public double goalRadiansPerSecond() {
    return goalRadiansPerSecond;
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

  @Override
  public double testPosition() {
    return NO_POSITION;
  }

  @Override
  public double testVelocity() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public SoftLimits testTravel() {
    return SoftLimits.UNLIMITED;
  }
}
