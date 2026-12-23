package org.team11785.starforge.mechanism.turret;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotionSwitchable;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.enable.DriverStationEnableState;
import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;
import org.team11785.starforge.mechanism.seed.NoPositionSeed;
import org.team11785.starforge.mechanism.seed.PositionSeed;
import org.team11785.starforge.mechanism.seed.SeedTarget;
import org.team11785.starforge.mechanism.tunable.MechanismTuning;
import org.team11785.starforge.mechanism.turret.io.TurretIO;
import org.team11785.starforge.mechanism.turret.io.TurretIOInputsAutoLogged;
import org.team11785.starforge.mechanism.voltagetest.VoltageTestable;
import org.wpilib.command2.SubsystemBase;

/**
 * A turret inside its cable wrap. {@link #setGoalAngle} drives to a turret angle the short way or
 * unwinds; {@link #aimFieldRelative} keeps it pointing at a field direction while the robot drives
 * and spins. On enable it holds the angle it is at. The goal is NaN while it runs open loop or is
 * stopped.
 */
public class Turret extends SubsystemBase implements VoltageTestable, MotionSwitchable, SeedTarget {
  private static final double NO_GOAL = Double.NaN;
  private static final double STILL = 0.0;

  private final TurretConfig config;
  private final TurretIO io;
  private final HoldOnEnable holdOnEnable;
  private final MechanismTuning tuning;
  private final PositionSeed seed;
  private final TurretAimPlanner planner;
  private final TurretIOInputsAutoLogged inputs = new TurretIOInputsAutoLogged();
  private final String goalKey;
  private final String goalRateKey;
  private final String trackingKey;
  private final String reachableKey;
  private final String atGoalKey;
  private boolean hasGoal = false;

  public Turret(TurretConfig config, TurretIO io) {
    this(
        config,
        io,
        new DriverStationEnableState(),
        MechanismTuning.fixed(config.gains(), config.motion()),
        new NoPositionSeed());
  }

  /**
   * A turret whose motor encoder may be set and checked by an outside sensor: pass an {@code
   * ExternalPositionSeed}, or {@code NoPositionSeed} for the rotor sensor alone.
   */
  public Turret(
      TurretConfig config,
      TurretIO io,
      EnableState enableState,
      MechanismTuning tuning,
      PositionSeed seed) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.tuning = tuning;
    this.seed = seed;
    holdOnEnable = new HoldOnEnable(enableState);
    planner = new TurretAimPlanner(config);
    goalKey = config.name() + "/GoalRadians";
    goalRateKey = config.name() + "/GoalRateRadPerSec";
    trackingKey = config.name() + "/Tracking";
    reachableKey = config.name() + "/GoalReachable";
    atGoalKey = config.name() + "/AtGoal";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    seed.update(this);
    holdAngleOnEnable();
    applyTuning();
    Logger.recordOutput(goalKey, goalRadians());
    Logger.recordOutput(goalRateKey, hasGoal ? planner.goalRateRadPerSec() : STILL);
    Logger.recordOutput(trackingKey, hasGoal && planner.tracking());
    Logger.recordOutput(reachableKey, planner.goalReachable());
    Logger.recordOutput(atGoalKey, atGoal());
  }

  /** Drives to a turret angle (any turn of it) with the Motion Magic profile. */
  public void setGoalAngle(double angleRadians) {
    holdOnEnable.commanded();
    planner.planMove(angleRadians, inputs.positionRadians);
    sendPlan();
  }

  /**
   * Points the turret at a field direction. Call every loop while aiming.
   *
   * @param fieldAngleRadians the wanted field direction
   * @param fieldRateRadPerSec how fast that direction is turning (from the shot solution)
   * @param robotHeadingRadians the robot's field heading
   * @param robotOmegaRadPerSec the robot's turn rate, counter-clockwise positive
   */
  public void aimFieldRelative(
      double fieldAngleRadians,
      double fieldRateRadPerSec,
      double robotHeadingRadians,
      double robotOmegaRadPerSec) {
    holdOnEnable.commanded();
    planner.planFieldAim(
        fieldAngleRadians,
        fieldRateRadPerSec,
        robotHeadingRadians,
        robotOmegaRadPerSec,
        inputs.positionRadians);
    sendPlan();
  }

  @Override
  public void runVoltage(double volts) {
    holdOnEnable.commanded();
    clearGoal();
    io.runVoltage(volts);
  }

  @Override
  public void stop() {
    holdOnEnable.commanded();
    clearGoal();
    io.stop();
  }

  /** Sets what the encoder reads now, without moving. */
  public void resetAngle(double angleRadians) {
    io.resetAngle(angleRadians);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    io.useMotion(constraints);
  }

  public boolean atGoal() {
    return Math.abs(inputs.positionRadians - goalRadians()) <= config.toleranceRadians();
  }

  public double angleRadians() {
    return inputs.positionRadians;
  }

  public double goalRadians() {
    return hasGoal ? planner.goalRadians() : NO_GOAL;
  }

  /** Where the turret points on the field now. */
  public double fieldAngleRadians(double robotHeadingRadians) {
    return planner.frame().fieldAngleOf(inputs.positionRadians, robotHeadingRadians);
  }

  public TurretFrame frame() {
    return planner.frame();
  }

  @Override
  public void holdStepValue(double angleRadians) {
    setGoalAngle(angleRadians);
  }

  @Override
  public double measuredStepValue() {
    return angleRadians();
  }

  @Override
  public double seedPosition() {
    return inputs.positionRadians;
  }

  @Override
  public double seedVelocity() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void reseed(double position) {
    resetAngle(position);
  }

  private void sendPlan() {
    hasGoal = true;
    planner.sendTo(io);
  }

  private void clearGoal() {
    hasGoal = false;
  }

  private void holdAngleOnEnable() {
    if (holdOnEnable.shouldHold()) {
      setGoalAngle(inputs.positionRadians);
    }
  }

  private void applyTuning() {
    if (tuning.gains().changed()) {
      io.useGains(tuning.gains().gains());
    }
    if (tuning.motion().changed()) {
      io.useMotion(tuning.motion().motion());
    }
  }

  @Override
  public double testPosition() {
    return inputs.positionRadians;
  }

  @Override
  public double testVelocity() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public SoftLimits testTravel() {
    return config.cableWrap();
  }
}
