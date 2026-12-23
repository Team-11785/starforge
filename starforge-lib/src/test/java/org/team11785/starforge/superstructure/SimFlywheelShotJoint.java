package org.team11785.starforge.superstructure;

import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOInputs;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOSim;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** A simulated flywheel that follows the shot's speed while told to. */
final class SimFlywheelShotJoint implements SuperstructureJoint, ShotFollower {
  private final FlywheelConfig config;
  private final FlywheelIOSim io;
  private final FlywheelIOInputs inputs = new FlywheelIOInputs();
  private boolean following = false;
  private double goalRadiansPerSecond = Double.NaN;

  SimFlywheelShotJoint(FlywheelConfig config, FlywheelIOSim io) {
    this.config = config;
    this.io = io;
  }

  void updateInputs() {
    io.updateInputs(inputs);
  }

  @Override
  public void follow(MovingShotSolution shot, Pose2d robot, ChassisVelocities fieldSpeeds) {
    if (following) {
      spinAt(shot.flywheelRadiansPerSecond());
    }
  }

  @Override
  public String name() {
    return config.name();
  }

  @Override
  public void setGoal(double radiansPerSecond) {
    following = Double.isNaN(radiansPerSecond);
    goalRadiansPerSecond = Double.NaN;
    if (!following) {
      spinAt(radiansPerSecond);
    }
  }

  @Override
  public boolean atGoal() {
    return Math.abs(inputs.velocityRadiansPerSecond - goalRadiansPerSecond)
        <= config.toleranceRadiansPerSecond();
  }

  @Override
  public double position() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public double goal() {
    return goalRadiansPerSecond;
  }

  @Override
  public void hold() {
    setGoal(inputs.velocityRadiansPerSecond);
  }

  private void spinAt(double radiansPerSecond) {
    goalRadiansPerSecond = radiansPerSecond;
    io.runVelocity(radiansPerSecond);
  }
}
