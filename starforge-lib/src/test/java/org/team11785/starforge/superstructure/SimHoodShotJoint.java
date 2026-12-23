package org.team11785.starforge.superstructure;

import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** A simulated hood (a pivot) that follows the shot's launch angle while told to. */
final class SimHoodShotJoint implements SuperstructureJoint, ShotFollower {
  private final PivotConfig config;
  private final PivotIOSim io;
  private final PivotIOInputs inputs = new PivotIOInputs();
  private boolean following = false;
  private double goalRadians = Double.NaN;

  SimHoodShotJoint(PivotConfig config, PivotIOSim io) {
    this.config = config;
    this.io = io;
  }

  void updateInputs() {
    io.updateInputs(inputs);
  }

  @Override
  public void follow(MovingShotSolution shot, Pose2d robot, ChassisVelocities fieldSpeeds) {
    if (following) {
      runTo(shot.hoodRadians());
    }
  }

  @Override
  public String name() {
    return config.name();
  }

  @Override
  public void setGoal(double angleRadians) {
    following = Double.isNaN(angleRadians);
    goalRadians = Double.NaN;
    if (!following) {
      runTo(angleRadians);
    }
  }

  @Override
  public boolean atGoal() {
    return Math.abs(inputs.positionRadians - goalRadians) <= config.toleranceRadians();
  }

  @Override
  public double position() {
    return inputs.positionRadians;
  }

  @Override
  public double goal() {
    return goalRadians;
  }

  @Override
  public void hold() {
    setGoal(inputs.positionRadians);
  }

  private void runTo(double angleRadians) {
    goalRadians = config.travel().clamp(angleRadians);
    io.runToAngle(goalRadians);
  }
}
