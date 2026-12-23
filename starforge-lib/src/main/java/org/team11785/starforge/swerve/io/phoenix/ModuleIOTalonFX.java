/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicExpoTorqueCurrentFOC;
import com.ctre.phoenix6.controls.MotionMagicExpoVoltage;
import com.ctre.phoenix6.controls.TorqueCurrentFOC;
import com.ctre.phoenix6.controls.VelocityTorqueCurrentFOC;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import com.ctre.phoenix6.swerve.SwerveModuleConstants.ClosedLoopOutputType;
import java.util.Queue;
import org.team11785.starforge.hardware.phoenix.CANcoderConfigurationAttempt;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;
import org.team11785.starforge.hardware.phoenix.QueueDrain;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.io.ModuleIOInputs;
import org.team11785.starforge.swerve.steer.SteerExpoConstants;
import org.wpilib.math.filter.Debouncer;
import org.wpilib.math.filter.Debouncer.DebounceType;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;
import org.wpilib.units.measure.Voltage;

/**
 * A module with a Talon FX drive motor, a Talon FX steer motor and a CANcoder, configured from the
 * module constants Phoenix Tuner X generates. The steer runs Motion Magic Expo with the Slot0
 * gains.
 */
public class ModuleIOTalonFX implements ModuleIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String DRIVE_KIND = "Drive Talon FX";
  private static final String ENCODER_KIND = "Steer CANcoder";
  private static final String STEER_KIND = "Steer Talon FX";
  private static final String UNSUPPORTED_FEEDBACK =
      "ModuleIOTalonFX supports RemoteCANcoder, FusedCANcoder and SyncCANcoder steer feedback only.";

  private final SwerveModuleConstants<
          TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      constants;
  private final TalonFX driveTalon;
  private final TalonFX turnTalon;
  private final CANcoder cancoder;

  private final VoltageOut voltageRequest;
  private final MotionMagicExpoVoltage steerVoltageRequest;
  private final VelocityVoltage velocityVoltageRequest;
  private final TorqueCurrentFOC torqueCurrentRequest = new TorqueCurrentFOC(0);
  private final MotionMagicExpoTorqueCurrentFOC steerTorqueCurrentRequest =
      new MotionMagicExpoTorqueCurrentFOC(0.0);
  private final VelocityTorqueCurrentFOC velocityTorqueCurrentRequest =
      new VelocityTorqueCurrentFOC(0.0);

  private final Queue<Double> timestampQueue;
  private final StatusSignal<Angle> drivePosition;
  private final Queue<Double> drivePositionQueue;
  private final StatusSignal<AngularVelocity> driveVelocity;
  private final StatusSignal<Voltage> driveAppliedVolts;
  private final StatusSignal<Current> driveCurrent;
  private final StatusSignal<Temperature> driveTemp;
  private final StatusSignal<Angle> turnAbsolutePosition;
  private final StatusSignal<Angle> turnPosition;
  private final Queue<Double> turnPositionQueue;
  private final StatusSignal<AngularVelocity> turnVelocity;
  private final StatusSignal<Voltage> turnAppliedVolts;
  private final StatusSignal<Current> turnCurrent;
  private final StatusSignal<Temperature> turnTemp;

  private final Debouncer driveConnectedDebounce = disconnectDebouncer();
  private final Debouncer turnConnectedDebounce = disconnectDebouncer();
  private final Debouncer turnEncoderConnectedDebounce = disconnectDebouncer();

  public ModuleIOTalonFX(
      SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
          constants,
      CANBus canBus,
      PhoenixContext phoenix) {
    this.constants = constants;
    boolean useFoc = phoenix.settings().useFoc();
    voltageRequest = new VoltageOut(0).withEnableFOC(useFoc);
    steerVoltageRequest = new MotionMagicExpoVoltage(0.0).withEnableFOC(useFoc);
    velocityVoltageRequest = new VelocityVoltage(0.0).withEnableFOC(useFoc);
    driveTalon = new TalonFX(constants.DriveMotorId, canBus);
    turnTalon = new TalonFX(constants.SteerMotorId, canBus);
    cancoder = new CANcoder(constants.EncoderId, canBus);

    configureDriveMotor(canBus.getName());
    configureTurnMotor(canBus.getName());
    configureCancoder(canBus.getName());

    timestampQueue = phoenix.odometryThread().makeTimestampQueue();
    drivePosition = driveTalon.getPosition();
    drivePositionQueue = phoenix.odometryThread().registerSignal(drivePosition.clone());
    driveVelocity = driveTalon.getVelocity();
    driveAppliedVolts = driveTalon.getMotorVoltage();
    driveCurrent = driveTalon.getStatorCurrent();
    driveTemp = driveTalon.getDeviceTemp();
    turnAbsolutePosition = cancoder.getAbsolutePosition();
    turnPosition = turnTalon.getPosition();
    turnPositionQueue = phoenix.odometryThread().registerSignal(turnPosition.clone());
    turnVelocity = turnTalon.getVelocity();
    turnAppliedVolts = turnTalon.getMotorVoltage();
    turnCurrent = turnTalon.getStatorCurrent();
    turnTemp = turnTalon.getDeviceTemp();

    setSignalRates(phoenix);
    ParentDevice.optimizeBusUtilizationForAll(driveTalon, turnTalon);
    phoenix.signals().register(canBus.getName(), allSignals());
  }

  @Override
  public void updateInputs(ModuleIOInputs inputs) {
    updateDriveInputs(inputs);
    updateTurnInputs(inputs);
    inputs.odometryTimestamps = QueueDrain.toDoubles(timestampQueue);
    inputs.odometryDrivePositionsRad = QueueDrain.rotationsToRadians(drivePositionQueue);
    inputs.odometryTurnPositions = QueueDrain.rotationsToRotation2d(turnPositionQueue);
  }

  @Override
  public void setDriveOpenLoop(double output) {
    if (constants.DriveMotorClosedLoopOutput == ClosedLoopOutputType.TorqueCurrentFOC) {
      driveTalon.setControl(torqueCurrentRequest.withOutput(output));
    } else {
      driveTalon.setControl(voltageRequest.withOutput(output));
    }
  }

  @Override
  public void setTurnOpenLoop(double output) {
    if (constants.SteerMotorClosedLoopOutput == ClosedLoopOutputType.TorqueCurrentFOC) {
      turnTalon.setControl(torqueCurrentRequest.withOutput(output));
    } else {
      turnTalon.setControl(voltageRequest.withOutput(output));
    }
  }

  @Override
  public void setDriveVelocity(double velocityRadPerSec, double accelerationRadPerSecSq) {
    double velocityRotPerSec = UnitConversions.radiansToRotations(velocityRadPerSec);
    double accelerationRotPerSecSq = UnitConversions.radiansToRotations(accelerationRadPerSecSq);
    if (constants.DriveMotorClosedLoopOutput == ClosedLoopOutputType.TorqueCurrentFOC) {
      driveTalon.setControl(
          velocityTorqueCurrentRequest
              .withVelocity(velocityRotPerSec)
              .withAcceleration(accelerationRotPerSecSq));
    } else {
      driveTalon.setControl(
          velocityVoltageRequest
              .withVelocity(velocityRotPerSec)
              .withAcceleration(accelerationRotPerSecSq));
    }
  }

  @Override
  public void setTurnPosition(Rotation2d rotation) {
    double rotations = rotation.getRotations();
    if (constants.SteerMotorClosedLoopOutput == ClosedLoopOutputType.TorqueCurrentFOC) {
      turnTalon.setControl(steerTorqueCurrentRequest.withPosition(rotations));
    } else {
      turnTalon.setControl(steerVoltageRequest.withPosition(rotations));
    }
  }

  private void configureDriveMotor(String busName) {
    TalonFXConfiguration driveConfig = constants.DriveMotorInitialConfigs;
    driveConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    driveConfig.Slot0 = constants.DriveMotorGains;
    driveConfig.Feedback.SensorToMechanismRatio = constants.DriveMotorGearRatio;
    driveConfig.TorqueCurrent.PeakForwardTorqueCurrent = constants.SlipCurrent;
    driveConfig.TorqueCurrent.PeakReverseTorqueCurrent = -constants.SlipCurrent;
    driveConfig.CurrentLimits.StatorCurrentLimit = constants.SlipCurrent;
    driveConfig.CurrentLimits.StatorCurrentLimitEnable = true;
    driveConfig.MotorOutput.Inverted = inversion(constants.DriveMotorInverted);
    PhoenixRetry retry = PhoenixRetry.forDevice(DRIVE_KIND, constants.DriveMotorId, busName);
    retry.applyConfiguration(driveTalon, driveConfig);
    retry.setPosition(driveTalon, 0.0);
  }

  private void configureTurnMotor(String busName) {
    TalonFXConfiguration turnConfig = new TalonFXConfiguration();
    turnConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    turnConfig.Slot0 = constants.SteerMotorGains;
    turnConfig.Feedback.FeedbackRemoteSensorID = constants.EncoderId;
    turnConfig.Feedback.FeedbackSensorSource = feedbackSource();
    turnConfig.Feedback.RotorToSensorRatio = constants.SteerMotorGearRatio;
    double steerRatio = constants.SteerMotorGearRatio;
    turnConfig.MotionMagic.MotionMagicCruiseVelocity =
        SteerExpoConstants.cruiseVelocityRotPerSec(steerRatio);
    turnConfig.MotionMagic.MotionMagicAcceleration =
        SteerExpoConstants.accelerationRotPerSecSq(steerRatio);
    turnConfig.MotionMagic.MotionMagicExpo_kV = SteerExpoConstants.kvVoltsPerRotPerSec(steerRatio);
    turnConfig.MotionMagic.MotionMagicExpo_kA = SteerExpoConstants.KA_VOLTS_PER_ROT_PER_SEC_SQ;
    turnConfig.ClosedLoopGeneral.ContinuousWrap = true;
    turnConfig.MotorOutput.Inverted = inversion(constants.SteerMotorInverted);
    PhoenixRetry.forDevice(STEER_KIND, constants.SteerMotorId, busName)
        .applyConfiguration(turnTalon, turnConfig);
  }

  private FeedbackSensorSourceValue feedbackSource() {
    return switch (constants.FeedbackSource) {
      case RemoteCANcoder -> FeedbackSensorSourceValue.RemoteCANcoder;
      case FusedCANcoder -> FeedbackSensorSourceValue.FusedCANcoder;
      case SyncCANcoder -> FeedbackSensorSourceValue.SyncCANcoder;
      default -> throw new IllegalArgumentException(UNSUPPORTED_FEEDBACK);
    };
  }

  private void configureCancoder(String busName) {
    CANcoderConfiguration cancoderConfig = constants.EncoderInitialConfigs;
    cancoderConfig.MagnetSensor.MagnetOffset = constants.EncoderOffset;
    cancoderConfig.MagnetSensor.SensorDirection =
        constants.EncoderInverted
            ? SensorDirectionValue.Clockwise_Positive
            : SensorDirectionValue.CounterClockwise_Positive;
    PhoenixRetry.forDevice(ENCODER_KIND, constants.EncoderId, busName)
        .applyConfiguration(new CANcoderConfigurationAttempt(cancoder, cancoderConfig));
  }

  private void setSignalRates(PhoenixContext phoenix) {
    BaseStatusSignal.setUpdateFrequencyForAll(
        phoenix.odometryThread().odometryHz(), drivePosition, turnPosition);
    BaseStatusSignal.setUpdateFrequencyForAll(
        phoenix.settings().controlSignalHz(),
        driveVelocity,
        driveAppliedVolts,
        turnAbsolutePosition,
        turnVelocity,
        turnAppliedVolts);
    BaseStatusSignal.setUpdateFrequencyForAll(
        phoenix.settings().healthSignalHz(), driveCurrent, driveTemp, turnCurrent, turnTemp);
  }

  private BaseStatusSignal[] allSignals() {
    return new BaseStatusSignal[] {
      drivePosition,
      driveVelocity,
      driveAppliedVolts,
      driveCurrent,
      driveTemp,
      turnAbsolutePosition,
      turnPosition,
      turnVelocity,
      turnAppliedVolts,
      turnCurrent,
      turnTemp
    };
  }

  private void updateDriveInputs(ModuleIOInputs inputs) {
    boolean driveOk =
        BaseStatusSignal.isAllGood(drivePosition, driveVelocity, driveAppliedVolts, driveCurrent);
    inputs.driveConnected = driveConnectedDebounce.calculate(driveOk);
    inputs.drivePositionRad = UnitConversions.rotationsToRadians(drivePosition.getValueAsDouble());
    inputs.driveVelocityRadPerSec =
        UnitConversions.rotationsToRadians(driveVelocity.getValueAsDouble());
    inputs.driveAppliedVolts = driveAppliedVolts.getValueAsDouble();
    inputs.driveCurrentAmps = driveCurrent.getValueAsDouble();
    inputs.driveTempCelsius = driveTemp.getValueAsDouble();
  }

  private void updateTurnInputs(ModuleIOInputs inputs) {
    boolean turnOk =
        BaseStatusSignal.isAllGood(turnPosition, turnVelocity, turnAppliedVolts, turnCurrent);
    boolean turnEncoderOk = BaseStatusSignal.isAllGood(turnAbsolutePosition);
    inputs.turnConnected = turnConnectedDebounce.calculate(turnOk);
    inputs.turnEncoderConnected = turnEncoderConnectedDebounce.calculate(turnEncoderOk);
    inputs.turnAbsolutePosition = Rotation2d.fromRotations(turnAbsolutePosition.getValueAsDouble());
    inputs.turnPosition = Rotation2d.fromRotations(turnPosition.getValueAsDouble());
    inputs.turnVelocityRadPerSec =
        UnitConversions.rotationsToRadians(turnVelocity.getValueAsDouble());
    inputs.turnAppliedVolts = turnAppliedVolts.getValueAsDouble();
    inputs.turnCurrentAmps = turnCurrent.getValueAsDouble();
    inputs.turnTempCelsius = turnTemp.getValueAsDouble();
  }

  private static InvertedValue inversion(boolean clockwisePositive) {
    return clockwisePositive
        ? InvertedValue.Clockwise_Positive
        : InvertedValue.CounterClockwise_Positive;
  }

  private static Debouncer disconnectDebouncer() {
    return new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.FALLING);
  }
}
