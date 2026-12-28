/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.swerve;

import edu.wpi.first.hal.FRCNetComm.tInstances;
import edu.wpi.first.hal.FRCNetComm.tResourceType;
import edu.wpi.first.hal.HAL;
import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.concurrent.locks.Lock;
import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.swerve.odometry.SwerveOdometry;

/**
 * The swerve drive. Commands talk to this class only; it hides the modules, the heading source and
 * the odometry behind it. Build it with {@link SwerveDriveFactory}.
 */
public class Drive extends SubsystemBase {
  private static final double LOOP_PERIOD_SECS = 0.02;
  private static final String SETPOINTS_KEY = "SwerveStates/Setpoints";
  private static final String OPTIMIZED_SETPOINTS_KEY = "SwerveStates/SetpointsOptimized";
  private static final String CHASSIS_SETPOINT_KEY = "SwerveChassisSpeeds/Setpoints";
  private static final SwerveModuleState[] NO_STATES = new SwerveModuleState[] {};

  private final Module[] modules;
  private final SwerveModuleState[] pointedStates;
  private final HeadingSource headingSource;
  private final SwerveOdometry odometry;
  private final SwerveDriveKinematics kinematics;
  private final DriveConfig config;
  private final Lock odometryLock;

  /**
   * @param modules in {@link ModuleCorner} order
   * @param odometryLock the same lock the odometry thread writes samples under
   */
  public Drive(
      Module[] modules,
      HeadingSource headingSource,
      SwerveOdometry odometry,
      SwerveDriveKinematics kinematics,
      DriveConfig config,
      Lock odometryLock) {
    this.modules = modules;
    this.pointedStates = stoppedStates(modules.length);
    this.headingSource = headingSource;
    this.odometry = odometry;
    this.kinematics = kinematics;
    this.config = config;
    this.odometryLock = odometryLock;
    HAL.report(tResourceType.kResourceType_RobotDrive, tInstances.kRobotDriveSwerve_AdvantageKit);
    //fix so you dont need to call it to start it logging.
    getPose();
  }

  @Override
  public void periodic() {
    readInputs();
    if (DriverStation.isDisabled()) {
      stopModules();
    }
    updateOdometry();
  }

  /** Runs the drive at a robot-relative velocity, in meters and radians per second. */
  public void runVelocity(ChassisSpeeds speeds) {
    ChassisSpeeds discreteSpeeds = ChassisSpeeds.discretize(speeds, LOOP_PERIOD_SECS);
    SwerveModuleState[] setpointStates = kinematics.toSwerveModuleStates(discreteSpeeds);
    SwerveDriveKinematics.desaturateWheelSpeeds(
        setpointStates, config.maxLinearSpeedMetersPerSec());
    Logger.recordOutput(SETPOINTS_KEY, setpointStates);
    Logger.recordOutput(CHASSIS_SETPOINT_KEY, discreteSpeeds);
    for (int i = 0; i < modules.length; i++) {
      modules[i].runSetpoint(setpointStates[i]);
    }
    Logger.recordOutput(OPTIMIZED_SETPOINTS_KEY, setpointStates);
  }

  /** Runs every drive motor open loop with the modules held straight. */
  public void runCharacterization(double output) {
    for (Module module : modules) {
      module.runCharacterization(output);
    }
  }

  /** Holds every drive motor at zero output and drives every steer motor at the given volts. */
  public void runSteerCharacterization(double volts) {
    for (Module module : modules) {
      module.runSteerCharacterization(volts);
    }
  }

  /**
   * Holds every drive motor at zero output and steers every module to the same angle, which is
   * logged so steer step responses can be graded against it.
   */
  public void pointModules(Rotation2d angle) {
    for (int i = 0; i < modules.length; i++) {
      modules[i].pointAt(angle);
      pointedStates[i].angle = angle;
    }
    Logger.recordOutput(OPTIMIZED_SETPOINTS_KEY, pointedStates);
  }

  public void stop() {
    runVelocity(new ChassisSpeeds());
  }

  /**
   * Stops and turns the modules into an X so the robot is hard to push. They return to normal the
   * next time a nonzero velocity is requested.
   */
  public void stopWithX() {
    Rotation2d[] headings = new Rotation2d[modules.length];
    for (int i = 0; i < modules.length; i++) {
      headings[i] = config.moduleTranslations()[i].getAngle();
    }
    kinematics.resetHeadings(headings);
    stop();
  }

  @AutoLogOutput(key = "Odometry/Robot")
  public Pose2d getPose() {
    return odometry.getPose();
  }

  public Rotation2d getRotation() {
    return getPose().getRotation();
  }

  public void setPose(Pose2d pose) {
    odometry.resetPose(pose, getModulePositions());
  }

  public void addVisionMeasurement(
      Pose2d visionRobotPoseMeters,
      double timestampSeconds,
      Matrix<N3, N1> visionMeasurementStdDevs) {
    odometry.addVisionMeasurement(
        visionRobotPoseMeters, timestampSeconds, visionMeasurementStdDevs);
  }

  /** The measured robot-relative speeds. */
  @AutoLogOutput(key = "SwerveChassisSpeeds/Measured")
  public ChassisSpeeds getChassisSpeeds() {
    return kinematics.toChassisSpeeds(getModuleStates());
  }

  public double getMaxLinearSpeedMetersPerSec() {
    return config.maxLinearSpeedMetersPerSec();
  }

  public double getMaxAngularSpeedRadPerSec() {
    return config.maxAngularSpeedRadPerSec();
  }

  public double getDriveBaseRadiusMeters() {
    return config.driveBaseRadiusMeters();
  }

  public double getWheelRadiusMeters() {
    return config.wheelRadiusMeters();
  }

  public int getModuleCount() {
    return modules.length;
  }

  /** Timestamps of this loop's high-rate odometry samples, shared by every module. */
  public double[] getOdometrySampleTimestamps() {
    return modules[0].getOdometryTimestamps();
  }

  /** One module's steer angle at one of this loop's high-rate odometry samples. */
  public Rotation2d getModuleAngleAtSample(int moduleIndex, int sampleIndex) {
    return modules[moduleIndex].getOdometryPositions()[sampleIndex].angle;
  }

  /** One module's steer angle in mechanism rotations. */
  public double getSteerPositionRotations(int moduleIndex) {
    return modules[moduleIndex].getSteerPositionRotations();
  }

  /** One module's steer speed in mechanism rotations per second. */
  public double getSteerVelocityRotationsPerSec(int moduleIndex) {
    return modules[moduleIndex].getSteerVelocityRotationsPerSec();
  }

  public double getSteerAppliedVolts(int moduleIndex) {
    return modules[moduleIndex].getSteerAppliedVolts();
  }

  /** Every drive wheel's position in radians. */
  public double[] getWheelRadiusCharacterizationPositions() {
    double[] values = new double[modules.length];
    for (int i = 0; i < modules.length; i++) {
      values[i] = modules[i].getWheelRadiusCharacterizationPosition();
    }
    return values;
  }

  /** The drive wheels' average velocity in rotations per second (Phoenix native units). */
  public double getFFCharacterizationVelocity() {
    double total = 0.0;
    for (Module module : modules) {
      total += module.getFFCharacterizationVelocity();
    }
    return total / modules.length;
  }

  /** Reads every sensor while the odometry thread is paused, so all samples line up. */
  private void readInputs() {
    odometryLock.lock();
    try {
      headingSource.periodic();
      for (Module module : modules) {
        module.periodic();
      }
    } finally {
      odometryLock.unlock();
    }
  }

  private static SwerveModuleState[] stoppedStates(int moduleCount) {
    SwerveModuleState[] states = new SwerveModuleState[moduleCount];
    for (int i = 0; i < moduleCount; i++) {
      states[i] = new SwerveModuleState();
    }
    return states;
  }

  private void stopModules() {
    for (Module module : modules) {
      module.stop();
    }
    Logger.recordOutput(SETPOINTS_KEY, NO_STATES);
    Logger.recordOutput(OPTIMIZED_SETPOINTS_KEY, NO_STATES);
  }

  /** Feeds every odometry sample from this loop into the pose estimate. */
  private void updateOdometry() {
    double[] sampleTimestamps = modules[0].getOdometryTimestamps();
    for (int sample = 0; sample < sampleTimestamps.length; sample++) {
      odometry.addSample(sampleTimestamps[sample], sample, getOdometryPositions(sample));
    }
  }

  private SwerveModulePosition[] getOdometryPositions(int sample) {
    SwerveModulePosition[] positions = new SwerveModulePosition[modules.length];
    for (int i = 0; i < modules.length; i++) {
      positions[i] = modules[i].getOdometryPositions()[sample];
    }
    return positions;
  }

  @AutoLogOutput(key = "SwerveStates/Measured")
  private SwerveModuleState[] getModuleStates() {
    SwerveModuleState[] states = new SwerveModuleState[modules.length];
    for (int i = 0; i < modules.length; i++) {
      states[i] = modules[i].getState();
    }
    return states;
  }

  private SwerveModulePosition[] getModulePositions() {
    SwerveModulePosition[] positions = new SwerveModulePosition[modules.length];
    for (int i = 0; i < modules.length; i++) {
      positions[i] = modules[i].getPosition();
    }
    return positions;
  }
}
