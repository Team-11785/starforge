/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.swerve;

import java.util.concurrent.locks.Lock;
import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.swerve.odometry.SwerveOdometry;
import org.team11785.starforge.swerve.setpoint.DriveSetpoint;
import org.team11785.starforge.swerve.setpoint.SetpointPlanner;
import org.team11785.starforge.swerve.setpoint.SetpointTracker;
import org.team11785.starforge.vision.trust.MeasurementStdDevs;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.driverstation.RobotState;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveModuleAcceleration;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.kinematics.SwerveModuleVelocity;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/**
 * The swerve drive. Commands talk to this class only; it hides the modules, the heading source and
 * the odometry behind it. Build it with {@link SwerveDriveFactory}.
 */
public class Drive extends SubsystemBase {
  private static final String USAGE_RESOURCE = "RobotDrive";
  private static final String USAGE_DATA = "Swerve_AdvantageKit";
  private static final double LOOP_PERIOD_SECS = 0.02;
  private static final String SETPOINTS_KEY = "SwerveStates/Setpoints";
  private static final String OPTIMIZED_SETPOINTS_KEY = "SwerveStates/SetpointsOptimized";
  private static final String CHASSIS_SETPOINT_KEY = "SwerveChassisSpeeds/Setpoints";
  private static final ChassisVelocities STANDING_STILL = new ChassisVelocities();
  private static final SwerveModuleVelocity[] NO_STATES = new SwerveModuleVelocity[] {};

  private final Module[] modules;
  private final SwerveModuleVelocity[] pointedStates;
  private final SwerveModuleVelocity[] optimizedStates;
  private final HeadingSource headingSource;
  private final SwerveOdometry odometry;
  private final SwerveDriveKinematics kinematics;
  private final DriveConfig config;
  private final Lock odometryLock;
  private final SetpointTracker setpoints;
  private StopRequest stopRequest = StopRequest.NONE;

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
      Lock odometryLock,
      SetpointPlanner setpointPlanner) {
    this.modules = modules;
    this.pointedStates = stoppedStates(modules.length);
    this.optimizedStates = stoppedStates(modules.length);
    this.headingSource = headingSource;
    this.odometry = odometry;
    this.kinematics = kinematics;
    this.config = config;
    this.odometryLock = odometryLock;
    setpoints = new SetpointTracker(setpointPlanner, config);
    HAL.reportUsage(USAGE_RESOURCE, USAGE_DATA);
  }

  @Override
  public void periodic() {
    readInputs();
    if (RobotState.isDisabled()) {
      stopModules();
    }
    updateOdometry();
    continueStopping();
  }

  /**
   * Runs the drive at a robot-relative velocity, in meters and radians per second, reached as fast
   * as the {@link SetpointPlanner} allows.
   */
  public void runVelocity(ChassisVelocities speeds) {
    stopRequest = StopRequest.NONE;
    runToward(speeds);
  }

  private void runToward(ChassisVelocities speeds) {
    runSetpoint(setpoints.next(getChassisSpeeds(), speeds, LOOP_PERIOD_SECS));
  }

  private void runSetpoint(DriveSetpoint setpoint) {
    ChassisVelocities discreteSpeeds = setpoint.velocities().discretize(LOOP_PERIOD_SECS);
    SwerveModuleVelocity[] setpointStates =
        SwerveDriveKinematics.desaturateWheelVelocities(
            kinematics.toSwerveModuleVelocities(discreteSpeeds),
            config.maxLinearSpeedMetersPerSec());
    SwerveModuleAcceleration[] accelerations =
        kinematics.toSwerveModuleAccelerations(
            setpoint.accelerations(), setpoint.velocities().omega);
    Logger.recordOutput(SETPOINTS_KEY, setpointStates);
    Logger.recordOutput(CHASSIS_SETPOINT_KEY, discreteSpeeds);
    for (int i = 0; i < modules.length; i++) {
      optimizedStates[i] = modules[i].runSetpoint(setpointStates[i], accelerations[i]);
    }
    Logger.recordOutput(OPTIMIZED_SETPOINTS_KEY, optimizedStates);
  }

  /** Runs every drive motor open loop with the modules held straight. */
  public void runCharacterization(double output) {
    releaseSetpoint();
    for (Module module : modules) {
      module.runCharacterization(output);
    }
  }

  /** Holds every drive motor at zero output and drives every steer motor at the given volts. */
  public void runSteerCharacterization(double volts) {
    releaseSetpoint();
    for (Module module : modules) {
      module.runSteerCharacterization(volts);
    }
  }

  /**
   * Holds every drive motor at zero output and steers every module to the same angle, which is
   * logged so steer step responses can be graded against it.
   */
  public void pointModules(Rotation2d angle) {
    releaseSetpoint();
    for (int i = 0; i < modules.length; i++) {
      modules[i].pointAt(angle);
      pointedStates[i].angle = angle;
    }
    Logger.recordOutput(OPTIMIZED_SETPOINTS_KEY, pointedStates);
  }

  /** Brakes to a standstill and stays there until told otherwise; calling it once is enough. */
  public void stop() {
    stopRequest = StopRequest.STOP;
  }

  /**
   * Brakes to a standstill, then turns the modules into an X so the robot is hard to push. They
   * return to normal the next time a nonzero velocity is requested.
   */
  public void stopWithX() {
    stopRequest = StopRequest.CROSS_WHEN_STOPPED;
  }

  /** The modules have been told to make the X {@link #stopWithX} asked for. */
  public boolean isCrossed() {
    return stopRequest == StopRequest.CROSSED;
  }

  /** A stop takes many loops of braking, long after the command that asked for it has ended. */
  private void continueStopping() {
    if (stopRequest == StopRequest.NONE) {
      return;
    }
    if (stopRequest == StopRequest.CROSS_WHEN_STOPPED && setpoints.isStopped()) {
      crossModules();
      stopRequest = StopRequest.CROSSED;
    }
    runToward(STANDING_STILL);
  }

  private void releaseSetpoint() {
    setpoints.release();
    stopRequest = StopRequest.NONE;
  }

  private void crossModules() {
    Rotation2d[] headings = new Rotation2d[modules.length];
    for (int i = 0; i < modules.length; i++) {
      headings[i] = config.moduleTranslations()[i].getAngle().orElse(Rotation2d.ZERO);
    }
    kinematics.resetHeadings(headings);
  }

  @AutoLogOutput(key = "Odometry/Robot")
  public Pose2d getPose() {
    return odometry.getPose();
  }

  /** How far off {@link #getPose} might be: small enough to shoot, or time to look at a tag. */
  @AutoLogOutput(key = "Odometry/StdDevs")
  public MeasurementStdDevs getPoseStdDevs() {
    return odometry.getPoseStdDevs();
  }

  public Rotation2d getRotation() {
    return getPose().getRotation();
  }

  /**
   * The heading before vision corrects it. Measure turns with this one: a camera nudge in the
   * middle of a spin is not the robot turning.
   */
  public Rotation2d getRawHeading() {
    return odometry.getRawHeading();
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
  public ChassisVelocities getChassisSpeeds() {
    return kinematics.toChassisVelocities(getModuleStates());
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

  private static SwerveModuleVelocity[] stoppedStates(int moduleCount) {
    SwerveModuleVelocity[] states = new SwerveModuleVelocity[moduleCount];
    for (int i = 0; i < moduleCount; i++) {
      states[i] = new SwerveModuleVelocity();
    }
    return states;
  }

  private void stopModules() {
    releaseSetpoint();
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
  private SwerveModuleVelocity[] getModuleStates() {
    SwerveModuleVelocity[] states = new SwerveModuleVelocity[modules.length];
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
