package org.team11785.starforge.mechanism.pivot;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.TravelLog;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotionSwitchable;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.enable.DriverStationEnableState;
import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;
import org.team11785.starforge.mechanism.homing.Homeable;
import org.team11785.starforge.mechanism.mount.MechanismMount;
import org.team11785.starforge.mechanism.pivot.io.PivotIO;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputsAutoLogged;
import org.team11785.starforge.mechanism.seed.NoPositionSeed;
import org.team11785.starforge.mechanism.seed.PositionSeed;
import org.team11785.starforge.mechanism.seed.SeedTarget;
import org.team11785.starforge.mechanism.tunable.MechanismTuning;
import org.team11785.starforge.mechanism.voltagetest.VoltageTestable;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.geometry.Pose3d;

/**
 * A pivot driven to angles within its soft limits. Its pose follows whatever it is mounted on, so a
 * wrist on an elevator carriage moves with the carriage in AdvantageScope. On enable it holds the
 * angle it is at until a command gives it a goal. The goal is NaN while it runs open loop or is
 * stopped.
 */
public class PivotArm extends SubsystemBase
    implements MechanismMount, VoltageTestable, Homeable, MotionSwitchable, SeedTarget {
  private static final double NO_GOAL = Double.NaN;

  private final PivotConfig config;
  private final PivotIO io;
  private final PivotPoses poses;
  private final HoldOnEnable holdOnEnable;
  private final MechanismTuning tuning;
  private final PositionSeed seed;
  private final PivotIOInputsAutoLogged inputs = new PivotIOInputsAutoLogged();
  private final String goalKey;
  private final TravelLog travelLog;
  private final String atGoalKey;
  private final String poseKey;
  private double goalRadians = NO_GOAL;

  public PivotArm(
      PivotConfig config, PivotIO io, MechanismMount mount, PivotVisualization visualization) {
    this(
        config,
        io,
        mount,
        visualization,
        new DriverStationEnableState(),
        MechanismTuning.fixed(config.gains(), config.motion()));
  }

  public PivotArm(
      PivotConfig config,
      PivotIO io,
      MechanismMount mount,
      PivotVisualization visualization,
      EnableState enableState,
      MechanismTuning tuning) {
    this(config, io, mount, visualization, enableState, tuning, new NoPositionSeed());
  }

  /**
   * A pivot whose motor encoder is set and checked by an outside sensor, for {@code
   * PivotEncoder.externalAbsolute()}: pass an {@code ExternalPositionSeed}.
   */
  public PivotArm(
      PivotConfig config,
      PivotIO io,
      MechanismMount mount,
      PivotVisualization visualization,
      EnableState enableState,
      MechanismTuning tuning,
      PositionSeed seed) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.tuning = tuning;
    this.seed = seed;
    poses = new PivotPoses(mount, visualization);
    holdOnEnable = new HoldOnEnable(enableState);
    goalKey = config.name() + "/GoalRadians";
    travelLog = new TravelLog(config.name(), config.travel(), config.hardwareLimits());
    atGoalKey = config.name() + "/AtGoal";
    poseKey = config.name() + "/Pose";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    seed.update(this);
    holdAngleOnEnable();
    applyTuning();
    poses.update(inputs.positionRadians);
    travelLog.write();
    Logger.recordOutput(goalKey, goalRadians);
    Logger.recordOutput(atGoalKey, atGoal());
    Logger.recordOutput(poseKey, poses.pose());
  }

  /** Moves to an angle, clamped to the soft limits. */
  public void setGoalAngle(double angleRadians) {
    holdOnEnable.commanded();
    goalRadians = config.travel().clamp(angleRadians);
    io.runToAngle(goalRadians);
  }

  @Override
  public void runVoltage(double volts) {
    holdOnEnable.commanded();
    goalRadians = NO_GOAL;
    io.runVoltage(volts);
  }

  @Override
  public void stop() {
    holdOnEnable.commanded();
    goalRadians = NO_GOAL;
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
    return Math.abs(inputs.positionRadians - goalRadians) <= config.toleranceRadians();
  }

  public double angleRadians() {
    return inputs.positionRadians;
  }

  public double goalRadians() {
    return goalRadians;
  }

  @Override
  public Pose3d mountPose() {
    return poses.pose();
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
  public void runHomingVoltage(double volts) {
    holdOnEnable.commanded();
    goalRadians = NO_GOAL;
    io.runHomingVoltage(volts);
  }

  @Override
  public double statorCurrentAmps() {
    return inputs.statorCurrentAmps;
  }

  @Override
  public double homingSpeed() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void finishHoming(double stopPosition) {
    resetAngle(stopPosition);
    setGoalAngle(stopPosition);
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
    return config.travel();
  }
}
