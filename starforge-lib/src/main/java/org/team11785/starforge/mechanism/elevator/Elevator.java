package org.team11785.starforge.mechanism.elevator;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIO;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputsAutoLogged;
import org.team11785.starforge.mechanism.mount.MechanismMount;
import org.team11785.starforge.mechanism.steptest.StepTestable;

/**
 * An elevator driven to heights within its soft limits. Logs its inputs, goal and component poses
 * under its name, and is a mount for whatever rides on its carriage.
 */
public class Elevator extends SubsystemBase implements MechanismMount, StepTestable {
  private final ElevatorConfig config;
  private final ElevatorIO io;
  private final ElevatorPoses poses;
  private final ElevatorIOInputsAutoLogged inputs = new ElevatorIOInputsAutoLogged();
  private final String goalKey;
  private final String atGoalKey;
  private final String stagePosesKey;
  private final String carriagePoseKey;
  private double goalMeters;

  public Elevator(ElevatorConfig config, ElevatorIO io, ElevatorPoses poses) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.poses = poses;
    goalMeters = config.travel().minimum();
    goalKey = config.name() + "/GoalMeters";
    atGoalKey = config.name() + "/AtGoal";
    stagePosesKey = config.name() + "/StagePoses";
    carriagePoseKey = config.name() + "/CarriagePose";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    poses.update(inputs.positionMeters);
    Logger.recordOutput(goalKey, goalMeters);
    Logger.recordOutput(atGoalKey, atGoal());
    Logger.recordOutput(stagePosesKey, poses.stagePoses());
    Logger.recordOutput(carriagePoseKey, poses.carriagePose());
  }

  /** Moves to a height, clamped to the soft limits. */
  public void setGoalHeight(double heightMeters) {
    goalMeters = config.travel().clamp(heightMeters);
    io.runToHeight(goalMeters);
  }

  public void runVoltage(double volts) {
    io.runVoltage(volts);
  }

  public void stop() {
    io.stop();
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
}
