package org.team11785.starforge.mechanism.elevator;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.TravelLog;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotionSwitchable;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIO;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputsAutoLogged;
import org.team11785.starforge.mechanism.enable.DriverStationEnableState;
import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;
import org.team11785.starforge.mechanism.homing.Homeable;
import org.team11785.starforge.mechanism.mount.MechanismMount;
import org.team11785.starforge.mechanism.seed.NoPositionSeed;
import org.team11785.starforge.mechanism.seed.PositionSeed;
import org.team11785.starforge.mechanism.seed.SeedTarget;
import org.team11785.starforge.mechanism.tunable.MechanismTuning;
import org.team11785.starforge.mechanism.voltagetest.VoltageTestable;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.geometry.Pose3d;

/**
 * An elevator driven to heights within its soft limits. Logs its inputs, goal and component poses
 * under its name, and is a mount for whatever rides on its carriage. On enable it holds the height
 * it is at until a command gives it a goal. The goal is NaN while it runs open loop or is stopped.
 */
public class Elevator extends SubsystemBase
    implements MechanismMount, VoltageTestable, Homeable, MotionSwitchable, SeedTarget {
  private static final double NO_GOAL = Double.NaN;

  private final ElevatorConfig config;
  private final ElevatorIO io;
  private final ElevatorPoses poses;
  private final HoldOnEnable holdOnEnable;
  private final MechanismTuning tuning;
  private final PositionSeed seed;
  private final ElevatorIOInputsAutoLogged inputs = new ElevatorIOInputsAutoLogged();
  private final String goalKey;
  private final TravelLog travelLog;
  private final String atGoalKey;
  private final String stagePosesKey;
  private final String carriagePoseKey;
  private double goalMeters = NO_GOAL;

  public Elevator(ElevatorConfig config, ElevatorIO io, ElevatorPoses poses) {
    this(
        config,
        io,
        poses,
        new DriverStationEnableState(),
        MechanismTuning.fixed(config.gains(), config.motion()));
  }

  public Elevator(
      ElevatorConfig config,
      ElevatorIO io,
      ElevatorPoses poses,
      EnableState enableState,
      MechanismTuning tuning) {
    this(config, io, poses, enableState, tuning, new NoPositionSeed());
  }

  /**
   * An elevator whose motor encoder is set and checked by an outside sensor (a linear absolute
   * encoder or a Systemcore limit switch): pass an {@code ExternalPositionSeed}.
   */
  public Elevator(
      ElevatorConfig config,
      ElevatorIO io,
      ElevatorPoses poses,
      EnableState enableState,
      MechanismTuning tuning,
      PositionSeed seed) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.poses = poses;
    this.tuning = tuning;
    this.seed = seed;
    holdOnEnable = new HoldOnEnable(enableState);
    goalKey = config.name() + "/GoalMeters";
    travelLog = new TravelLog(config.name(), config.travel(), config.hardwareLimits());
    atGoalKey = config.name() + "/AtGoal";
    stagePosesKey = config.name() + "/StagePoses";
    carriagePoseKey = config.name() + "/CarriagePose";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    seed.update(this);
    holdHeightOnEnable();
    applyTuning();
    poses.update(inputs.positionMeters);
    travelLog.write();
    Logger.recordOutput(goalKey, goalMeters);
    Logger.recordOutput(atGoalKey, atGoal());
    Logger.recordOutput(stagePosesKey, poses.stagePoses());
    Logger.recordOutput(carriagePoseKey, poses.carriagePose());
  }

  /** Moves to a height, clamped to the soft limits. */
  public void setGoalHeight(double heightMeters) {
    holdOnEnable.commanded();
    goalMeters = config.travel().clamp(heightMeters);
    io.runToHeight(goalMeters);
  }

  @Override
  public void runVoltage(double volts) {
    holdOnEnable.commanded();
    goalMeters = NO_GOAL;
    io.runVoltage(volts);
  }

  @Override
  public void stop() {
    holdOnEnable.commanded();
    goalMeters = NO_GOAL;
    io.stop();
  }

  /** Sets what the encoder reads now, without moving. */
  public void resetHeight(double heightMeters) {
    io.resetHeight(heightMeters);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    io.useMotion(constraints);
  }

  public boolean atGoal() {
    return Math.abs(inputs.positionMeters - goalMeters) <= config.toleranceMeters();
  }

  public double heightMeters() {
    return inputs.positionMeters;
  }

  public double goalMeters() {
    return goalMeters;
  }

  /** Stage poses for AdvantageScope components, innermost-driven first. */
  public Pose3d[] stagePoses() {
    return poses.stagePoses();
  }

  @Override
  public Pose3d mountPose() {
    return poses.carriagePose();
  }

  @Override
  public void holdStepValue(double heightMeters) {
    setGoalHeight(heightMeters);
  }

  @Override
  public double measuredStepValue() {
    return heightMeters();
  }

  @Override
  public void runHomingVoltage(double volts) {
    holdOnEnable.commanded();
    goalMeters = NO_GOAL;
    io.runHomingVoltage(volts);
  }

  @Override
  public double statorCurrentAmps() {
    return inputs.statorCurrentAmps;
  }

  @Override
  public double homingSpeed() {
    return inputs.velocityMetersPerSecond;
  }

  @Override
  public void finishHoming(double stopPosition) {
    resetHeight(stopPosition);
    setGoalHeight(stopPosition);
  }

  private void holdHeightOnEnable() {
    if (holdOnEnable.shouldHold()) {
      setGoalHeight(inputs.positionMeters);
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
    return inputs.positionMeters;
  }

  @Override
  public double seedVelocity() {
    return inputs.velocityMetersPerSecond;
  }

  @Override
  public void reseed(double position) {
    resetHeight(position);
  }

  @Override
  public double testPosition() {
    return inputs.positionMeters;
  }

  @Override
  public double testVelocity() {
    return inputs.velocityMetersPerSecond;
  }

  @Override
  public SoftLimits testTravel() {
    return config.travel();
  }
}
