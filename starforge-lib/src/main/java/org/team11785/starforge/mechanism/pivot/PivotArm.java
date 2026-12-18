package org.team11785.starforge.mechanism.pivot;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.mount.MechanismMount;
import org.team11785.starforge.mechanism.pivot.io.PivotIO;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputsAutoLogged;
import org.team11785.starforge.mechanism.steptest.StepTestable;

/**
 * A pivot driven to angles within its soft limits. Its pose follows whatever it is mounted on, so a
 * wrist on an elevator carriage moves with the carriage in AdvantageScope.
 */
public class PivotArm extends SubsystemBase implements MechanismMount, StepTestable {
  private static final double NO_ROLL = 0.0;
  private static final double NO_YAW = 0.0;

  private final PivotConfig config;
  private final PivotIO io;
  private final MechanismMount mount;
  private final PivotVisualization visualization;
  private final PivotIOInputsAutoLogged inputs = new PivotIOInputsAutoLogged();
  private final String goalKey;
  private final String atGoalKey;
  private final String poseKey;
  private double goalRadians;
  private Pose3d pose = Pose3d.kZero;

  public PivotArm(
      PivotConfig config, PivotIO io, MechanismMount mount, PivotVisualization visualization) {
    super(config.name());
    this.config = config;
    this.io = io;
    this.mount = mount;
    this.visualization = visualization;
    goalRadians = config.startingAngleRadians();
    goalKey = config.name() + "/GoalRadians";
    atGoalKey = config.name() + "/AtGoal";
    poseKey = config.name() + "/Pose";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(config.name(), inputs);
    pose = poseAt(inputs.positionRadians);
    Logger.recordOutput(goalKey, goalRadians);
    Logger.recordOutput(atGoalKey, atGoal());
    Logger.recordOutput(poseKey, pose);
  }

  /** Moves to an angle, clamped to the soft limits. */
  public void setGoalAngle(double angleRadians) {
    goalRadians = config.travel().clamp(angleRadians);
    io.runToAngle(goalRadians);
  }

  public void runVoltage(double volts) {
    io.runVoltage(volts);
  }

  public void stop() {
    io.stop();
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
    return pose;
  }

  @Override
  public void holdStepValue(double angleRadians) {
    setGoalAngle(angleRadians);
  }

  @Override
  public double measuredStepValue() {
    return angleRadians();
  }

  private Pose3d poseAt(double angleRadians) {
    double pitch =
        visualization.pitchPerRadian() * angleRadians + visualization.pitchOffsetRadians();
    return mount
        .mountPose()
        .transformBy(visualization.axisFromMount())
        .transformBy(new Transform3d(Translation3d.kZero, new Rotation3d(NO_ROLL, pitch, NO_YAW)));
  }
}
