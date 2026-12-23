/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.swerve;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.io.ModuleIOInputsAutoLogged;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveModuleAcceleration;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.kinematics.SwerveModuleVelocity;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.util.Alert;
import org.wpilib.util.Alert.Level;

/** One swerve module: logs its inputs under {@code Drive/Module<index>} and runs its setpoints. */
public class Module {
  private static final String LOG_KEY_PREFIX = "Drive/Module";

  private final ModuleIO io;
  private final ModuleIOInputsAutoLogged inputs = new ModuleIOInputsAutoLogged();
  private final String logKey;
  private final double wheelRadiusMeters;
  private final Alert driveDisconnectedAlert;
  private final Alert turnDisconnectedAlert;
  private final Alert turnEncoderDisconnectedAlert;
  private SwerveModulePosition[] odometryPositions = new SwerveModulePosition[] {};

  public Module(ModuleIO io, int index, double wheelRadiusMeters) {
    this.io = io;
    this.logKey = LOG_KEY_PREFIX + index;
    this.wheelRadiusMeters = wheelRadiusMeters;
    driveDisconnectedAlert = disconnectedAlert("drive motor", index);
    turnDisconnectedAlert = disconnectedAlert("turn motor", index);
    turnEncoderDisconnectedAlert = disconnectedAlert("turn encoder", index);
  }

  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(logKey, inputs);
    odometryPositions = samplePositions();
    driveDisconnectedAlert.set(!inputs.driveConnected);
    turnDisconnectedAlert.set(!inputs.turnConnected);
    turnEncoderDisconnectedAlert.set(!inputs.turnEncoderConnected);
  }

  /**
   * Runs the module toward the setpoint by the shortest turn.
   *
   * @param acceleration how the setpoint is changing, in any direction
   * @return the setpoint the motors were given: optimized, and slowed while the wheel still turns
   */
  public SwerveModuleVelocity runSetpoint(
      SwerveModuleVelocity setpoint, SwerveModuleAcceleration acceleration) {
    SwerveModuleVelocity state = setpoint.optimize(getAngle()).cosineScale(getAngle());
    io.setDriveVelocity(
        state.velocity / wheelRadiusMeters, alongWheel(acceleration) / wheelRadiusMeters);
    io.setTurnPosition(state.angle);
    return state;
  }

  /** The part of an acceleration the wheel can push for, the way it points now. */
  private double alongWheel(SwerveModuleAcceleration acceleration) {
    return acceleration.acceleration * acceleration.angle.minus(getAngle()).getCos();
  }

  /** Runs the drive motor open loop while holding the module straight. */
  public void runCharacterization(double output) {
    io.setDriveOpenLoop(output);
    io.setTurnPosition(Rotation2d.ZERO);
  }

  /** Holds the drive motor at zero output and drives the steer motor open loop. */
  public void runSteerCharacterization(double volts) {
    io.setDriveOpenLoop(0.0);
    io.setTurnOpenLoop(volts);
  }

  /** Holds the drive motor at zero output and steers the module to the given angle. */
  public void pointAt(Rotation2d angle) {
    io.setDriveOpenLoop(0.0);
    io.setTurnPosition(angle);
  }

  public void stop() {
    io.setDriveOpenLoop(0.0);
    io.setTurnOpenLoop(0.0);
  }

  public Rotation2d getAngle() {
    return inputs.turnPosition;
  }

  public double getSteerPositionRotations() {
    return inputs.turnPosition.getRotations();
  }

  public double getSteerVelocityRotationsPerSec() {
    return UnitConversions.radiansToRotations(inputs.turnVelocityRadPerSec);
  }

  public double getSteerAppliedVolts() {
    return inputs.turnAppliedVolts;
  }

  public double getPositionMeters() {
    return inputs.drivePositionRad * wheelRadiusMeters;
  }

  public double getVelocityMetersPerSec() {
    return inputs.driveVelocityRadPerSec * wheelRadiusMeters;
  }

  public SwerveModulePosition getPosition() {
    return new SwerveModulePosition(getPositionMeters(), getAngle());
  }

  public SwerveModuleVelocity getState() {
    return new SwerveModuleVelocity(getVelocityMetersPerSec(), getAngle());
  }

  /** The module positions at this loop's high-rate samples. */
  public SwerveModulePosition[] getOdometryPositions() {
    return odometryPositions;
  }

  public double[] getOdometryTimestamps() {
    return inputs.odometryTimestamps;
  }

  /** The drive wheel's position in radians. */
  public double getWheelRadiusCharacterizationPosition() {
    return inputs.drivePositionRad;
  }

  /** The drive wheel's velocity in rotations per second (Phoenix native units). */
  public double getFFCharacterizationVelocity() {
    return UnitConversions.radiansToRotations(inputs.driveVelocityRadPerSec);
  }

  /** All high-rate signals are sampled together, so every array has the timestamps' length. */
  private SwerveModulePosition[] samplePositions() {
    int sampleCount = inputs.odometryTimestamps.length;
    SwerveModulePosition[] positions = new SwerveModulePosition[sampleCount];
    for (int i = 0; i < sampleCount; i++) {
      double positionMeters = inputs.odometryDrivePositionsRad[i] * wheelRadiusMeters;
      positions[i] = new SwerveModulePosition(positionMeters, inputs.odometryTurnPositions[i]);
    }
    return positions;
  }

  private static Alert disconnectedAlert(String device, int index) {
    return new Alert("Disconnected " + device + " on module " + index + ".", Level.HIGH);
  }
}
