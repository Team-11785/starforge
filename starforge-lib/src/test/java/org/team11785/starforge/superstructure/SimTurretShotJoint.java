package org.team11785.starforge.superstructure;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.mechanism.turret.TurretAimPlanner;
import org.team11785.starforge.mechanism.turret.TurretConfig;
import org.team11785.starforge.mechanism.turret.io.TurretIOInputs;
import org.team11785.starforge.mechanism.turret.io.TurretIOSim;

/**
 * A simulated turret as a superstructure joint, standing in for a robot's own turret joint: a fixed
 * goal is a turret angle; {@link ShotFollower#FOLLOW_THE_SHOT} makes it aim field-relative at the
 * live solution, as {@code Turret.aimFieldRelative} does.
 */
final class SimTurretShotJoint implements SuperstructureJoint, ShotFollower {
  private final TurretConfig config;
  private final TurretIOSim io;
  private final TurretAimPlanner planner;
  private final TurretIOInputs inputs = new TurretIOInputs();
  private boolean following = false;
  private boolean aimedOnce = false;

  SimTurretShotJoint(TurretConfig config, TurretIOSim io) {
    this.config = config;
    this.io = io;
    planner = new TurretAimPlanner(config);
  }

  void updateInputs() {
    io.updateInputs(inputs);
  }

  double yawOnRobotRadians() {
    return planner.frame().robotYawOf(inputs.positionRadians);
  }

  double fieldAngleRadians(double robotHeadingRadians) {
    return planner.frame().fieldAngleOf(inputs.positionRadians, robotHeadingRadians);
  }

  @Override
  public void follow(MovingShotSolution shot, Pose2d robot, ChassisSpeeds fieldSpeeds) {
    if (!following) {
      return;
    }
    planner.planFieldAim(
        shot.fieldHeadingRadians(),
        shot.headingRateRadPerSec(),
        robot.getRotation().getRadians(),
        fieldSpeeds.omegaRadiansPerSecond,
        inputs.positionRadians);
    planner.sendTo(io);
    aimedOnce = true;
  }

  @Override
  public String name() {
    return config.name();
  }

  @Override
  public void setGoal(double angleRadians) {
    following = Double.isNaN(angleRadians);
    aimedOnce = false;
    if (!following) {
      planner.planMove(angleRadians, inputs.positionRadians);
      planner.sendTo(io);
    }
  }

  @Override
  public boolean atGoal() {
    boolean planned = !following || aimedOnce;
    return planned
        && Math.abs(inputs.positionRadians - planner.goalRadians()) <= config.toleranceRadians();
  }

  @Override
  public double position() {
    return inputs.positionRadians;
  }

  @Override
  public double goal() {
    return planner.goalRadians();
  }

  @Override
  public void hold() {
    setGoal(inputs.positionRadians);
  }
}
