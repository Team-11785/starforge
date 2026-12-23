package org.team11785.starforge.swerve.io.rev;

import com.revrobotics.REVLibError;
import com.revrobotics.spark.ClosedLoopSlot;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.config.SparkBaseConfig;
import java.util.Queue;
import org.team11785.starforge.hardware.phoenix.PhoenixOdometryThread;
import org.team11785.starforge.hardware.phoenix.QueueDrain;
import org.team11785.starforge.hardware.rev.HeldSparkSample;
import org.team11785.starforge.hardware.rev.MotorEncoderReader;
import org.team11785.starforge.hardware.rev.SparkBaseConfigTarget;
import org.team11785.starforge.hardware.rev.SparkConfigurationAttempt;
import org.team11785.starforge.hardware.rev.SparkControllerType;
import org.team11785.starforge.hardware.rev.SparkDevices;
import org.team11785.starforge.hardware.rev.SparkFeedbackReader;
import org.team11785.starforge.hardware.rev.SparkPositionReading;
import org.team11785.starforge.hardware.rev.SparkRetry;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.io.ModuleIOInputs;
import org.wpilib.math.filter.Debouncer;
import org.wpilib.math.filter.Debouncer.DebounceType;
import org.wpilib.math.geometry.Rotation2d;

/**
 * A module with a Spark drive and a Spark steer, in wheel and module radians.
 *
 * <p>Drive velocity runs on the Spark with its own kS and kV per wheel radian. Steering is the
 * Spark's position PID with wrapping, not a profile (no Motion Magic Expo equivalent). Odometry
 * samples are read on the shared odometry thread and stamped with the Systemcore clock at read
 * time: REVLib 2026 gives Spark status frames no timestamp, so the true sample time is up to one
 * frame period earlier than logged.
 */
public class ModuleIOSpark implements ModuleIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final String DRIVE_ROLE = "Drive";
  private static final String STEER_ROLE = "Steer";
  private static final double START_POSITION = 0.0;

  private final SparkBase drive;
  private final SparkBase steer;
  private final SparkClosedLoopController driveController;
  private final double driveKaVoltsPerRadPerSecSq;
  private final SparkClosedLoopController steerController;
  private final SparkFeedbackReader driveFeedback;
  private final SparkFeedbackReader steerFeedback;
  private final SteerAbsoluteEncoder absoluteEncoder;
  private final Queue<Double> timestampQueue;
  private final Queue<Double> drivePositionQueue;
  private final Queue<Double> steerPositionQueue;
  private final Debouncer driveConnectedDebounce = disconnectDebouncer();
  private final Debouncer steerConnectedDebounce = disconnectDebouncer();
  private final Debouncer encoderConnectedDebounce = disconnectDebouncer();

  public ModuleIOSpark(
      SparkModuleConstants module,
      SparkSwerveConstants drivetrain,
      SteerAbsoluteEncoder absoluteEncoder,
      SparkSettings settings,
      PhoenixOdometryThread odometryThread) {
    this.absoluteEncoder = absoluteEncoder;
    double odometryHz = odometryThread.odometryHz();
    drive = SparkDevices.create(drivetrain.drive().controller(), module.driveId());
    steer = SparkDevices.create(drivetrain.steer().controller(), module.steerId());
    SparkRetry driveRetry = configureDrive(module, drivetrain, settings, odometryHz);
    SparkRetry steerRetry = configureSteer(module, drivetrain, settings, odometryHz);
    driveFeedback = new MotorEncoderReader(drive.getEncoder(), driveRetry);
    driveFeedback.resetPosition(START_POSITION);
    steerFeedback = absoluteEncoder.steerFeedback(steer, steerRetry);
    driveController = drive.getClosedLoopController();
    driveKaVoltsPerRadPerSecSq = drivetrain.driveGains().kaVoltsPerRadPerSecSq();
    steerController = steer.getClosedLoopController();
    timestampQueue = odometryThread.makeTimestampQueue();
    drivePositionQueue = odometryThread.registerSignal(sample(drive, driveFeedback));
    steerPositionQueue = odometryThread.registerSignal(sample(steer, steerFeedback));
  }

  @Override
  public void updateInputs(ModuleIOInputs inputs) {
    updateDriveInputs(inputs);
    updateSteerInputs(inputs);
    inputs.odometryTimestamps = QueueDrain.toDoubles(timestampQueue);
    inputs.odometryDrivePositionsRad = QueueDrain.toDoubles(drivePositionQueue);
    inputs.odometryTurnPositions = QueueDrain.radiansToRotation2d(steerPositionQueue);
  }

  @Override
  public void setDriveOpenLoop(double volts) {
    driveController.setSetpoint(volts, ControlType.kVoltage);
  }

  @Override
  public void setTurnOpenLoop(double volts) {
    steerController.setSetpoint(volts, ControlType.kVoltage);
  }

  @Override
  public void setDriveVelocity(double velocityRadPerSec, double accelerationRadPerSecSq) {
    driveController.setSetpoint(
        velocityRadPerSec,
        ControlType.kVelocity,
        ClosedLoopSlot.kSlot0,
        driveKaVoltsPerRadPerSecSq * accelerationRadPerSecSq);
  }

  @Override
  public void setTurnPosition(Rotation2d rotation) {
    steerController.setSetpoint(rotation.getRadians(), ControlType.kPosition);
  }

  private SparkRetry configureDrive(
      SparkModuleConstants module,
      SparkSwerveConstants drivetrain,
      SparkSettings settings,
      double odometryHz) {
    SparkBaseConfig config = SparkDevices.newConfig(drivetrain.drive().controller());
    SparkSwerveConfigFactory.drive(
        new SparkBaseConfigTarget(config), drivetrain, module, settings, odometryHz);
    return apply(drive, config, DRIVE_ROLE, drivetrain.drive().controller(), module.driveId());
  }

  private SparkRetry configureSteer(
      SparkModuleConstants module,
      SparkSwerveConstants drivetrain,
      SparkSettings settings,
      double odometryHz) {
    SparkBaseConfig config = SparkDevices.newConfig(drivetrain.steer().controller());
    SparkBaseConfigTarget target = new SparkBaseConfigTarget(config);
    SparkSwerveConfigFactory.steer(target, drivetrain, settings, odometryHz);
    absoluteEncoder.configureSteer(target);
    return apply(steer, config, STEER_ROLE, drivetrain.steer().controller(), module.steerId());
  }

  private static SparkRetry apply(
      SparkBase spark, SparkBaseConfig config, String role, SparkControllerType type, int canId) {
    SparkRetry retry = SparkRetry.forDevice(SparkDevices.kind(role, type), canId);
    retry.retry(APPLY_CONFIGURATION, new SparkConfigurationAttempt(spark, config));
    return retry;
  }

  private static HeldSparkSample sample(SparkBase spark, SparkFeedbackReader feedback) {
    return new HeldSparkSample(new SparkPositionReading(spark, feedback));
  }

  private void updateDriveInputs(ModuleIOInputs inputs) {
    inputs.drivePositionRad = driveFeedback.position();
    boolean ok = readOk(drive);
    inputs.driveVelocityRadPerSec = driveFeedback.velocity();
    inputs.driveAppliedVolts = drive.getAppliedOutput() * drive.getBusVoltage();
    inputs.driveCurrentAmps = drive.getOutputCurrent();
    inputs.driveTempCelsius = drive.getMotorTemperature();
    inputs.driveConnected = driveConnectedDebounce.calculate(ok && readOk(drive));
  }

  private void updateSteerInputs(ModuleIOInputs inputs) {
    absoluteEncoder.sample();
    inputs.turnEncoderConnected = encoderConnectedDebounce.calculate(absoluteEncoder.connected());
    inputs.turnAbsolutePosition = Rotation2d.fromRadians(absoluteEncoder.absoluteRadians());
    inputs.turnPosition = Rotation2d.fromRadians(steerFeedback.position());
    boolean ok = readOk(steer);
    inputs.turnVelocityRadPerSec = steerFeedback.velocity();
    inputs.turnAppliedVolts = steer.getAppliedOutput() * steer.getBusVoltage();
    inputs.turnCurrentAmps = steer.getOutputCurrent();
    inputs.turnTempCelsius = steer.getMotorTemperature();
    inputs.turnConnected = steerConnectedDebounce.calculate(ok && readOk(steer));
  }

  private static boolean readOk(SparkBase spark) {
    return spark.getLastError() == REVLibError.kOk;
  }

  private static Debouncer disconnectDebouncer() {
    return new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.FALLING);
  }
}
