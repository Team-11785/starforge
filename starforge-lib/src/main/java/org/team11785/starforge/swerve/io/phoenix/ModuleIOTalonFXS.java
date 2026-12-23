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
import com.ctre.phoenix6.configs.CANdiConfiguration;
import com.ctre.phoenix6.configs.TalonFXSConfiguration;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.CANdi;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFXS;
import com.ctre.phoenix6.signals.BrushedMotorWiringValue;
import com.ctre.phoenix6.signals.ExternalFeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorArrangementValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import java.util.Queue;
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
 * A module with Talon FXS drive and steer controllers and a CANdi (PWM 1) absolute encoder,
 * configured from the module constants Phoenix Tuner X generates.
 */
public class ModuleIOTalonFXS implements ModuleIO {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String DRIVE_KIND = "Drive Talon FXS";
  private static final String STEER_KIND = "Steer Talon FXS";
  private static final String UNSUPPORTED_FEEDBACK =
      "ModuleIOTalonFXS supports RemoteCANdiPWM1, FusedCANdiPWM1 and SyncCANdiPWM1 steer feedback"
          + " only.";

  private final SwerveModuleConstants<
          TalonFXSConfiguration, TalonFXSConfiguration, CANdiConfiguration>
      constants;
  private final TalonFXS driveTalon;
  private final TalonFXS turnTalon;
  private final CANdi candi;

  private final VoltageOut voltageRequest;
  private final PositionVoltage positionVoltageRequest;
  private final VelocityVoltage velocityVoltageRequest;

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

  public ModuleIOTalonFXS(
      SwerveModuleConstants<TalonFXSConfiguration, TalonFXSConfiguration, CANdiConfiguration>
          constants,
      CANBus canBus,
      PhoenixContext phoenix) {
    this.constants = constants;
    boolean useFoc = phoenix.settings().useFoc();
    voltageRequest = new VoltageOut(0).withEnableFOC(useFoc);
    positionVoltageRequest = new PositionVoltage(0.0).withEnableFOC(useFoc);
    velocityVoltageRequest = new VelocityVoltage(0.0).withEnableFOC(useFoc);
    driveTalon = new TalonFXS(constants.DriveMotorId, canBus);
    turnTalon = new TalonFXS(constants.SteerMotorId, canBus);
    candi = new CANdi(constants.EncoderId, canBus);

    configureDriveMotor(canBus.getName());
    configureTurnMotor(canBus.getName());
    configureCandi();

    timestampQueue = phoenix.odometryThread().makeTimestampQueue();
    drivePosition = driveTalon.getPosition();
    drivePositionQueue = phoenix.odometryThread().registerSignal(drivePosition.clone());
    driveVelocity = driveTalon.getVelocity();
    driveAppliedVolts = driveTalon.getMotorVoltage();
    driveCurrent = driveTalon.getStatorCurrent();
    driveTemp = driveTalon.getDeviceTemp();
    turnAbsolutePosition = candi.getPWM1Position();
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
    driveTalon.setControl(voltageRequest.withOutput(output));
  }

  @Override
  public void setTurnOpenLoop(double output) {
    turnTalon.setControl(voltageRequest.withOutput(output));
  }

  @Override
  public void setDriveVelocity(double velocityRadPerSec, double accelerationRadPerSecSq) {
    double velocityRotPerSec = UnitConversions.radiansToRotations(velocityRadPerSec);
    double accelerationRotPerSecSq = UnitConversions.radiansToRotations(accelerationRadPerSecSq);
    driveTalon.setControl(
        velocityVoltageRequest
            .withVelocity(velocityRotPerSec)
            .withAcceleration(accelerationRotPerSecSq));
  }

  @Override
  public void setTurnPosition(Rotation2d rotation) {
    turnTalon.setControl(positionVoltageRequest.withPosition(rotation.getRotations()));
  }

  private void configureDriveMotor(String busName) {
    TalonFXSConfiguration driveConfig = constants.DriveMotorInitialConfigs;
    driveConfig.Commutation.MotorArrangement = driveArrangement();
    driveConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    driveConfig.Slot0 = constants.DriveMotorGains;
    driveConfig.ExternalFeedback.SensorToMechanismRatio = constants.DriveMotorGearRatio;
    driveConfig.CurrentLimits.StatorCurrentLimit = constants.SlipCurrent;
    driveConfig.CurrentLimits.StatorCurrentLimitEnable = true;
    driveConfig.MotorOutput.Inverted = inversion(constants.DriveMotorInverted);
    PhoenixRetry retry = PhoenixRetry.forDevice(DRIVE_KIND, constants.DriveMotorId, busName);
    retry.applyConfiguration(driveTalon, driveConfig);
    retry.setPosition(driveTalon, 0.0);
  }

  private void configureTurnMotor(String busName) {
    TalonFXSConfiguration turnConfig = new TalonFXSConfiguration();
    turnConfig.Commutation.MotorArrangement = steerArrangement();
    turnConfig.Commutation.BrushedMotorWiring = steerBrushedWiring();
    turnConfig.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    turnConfig.Slot0 = constants.SteerMotorGains;
    turnConfig.ExternalFeedback.FeedbackRemoteSensorID = constants.EncoderId;
    turnConfig.ExternalFeedback.ExternalFeedbackSensorSource = feedbackSource();
    turnConfig.ExternalFeedback.RotorToSensorRatio = constants.SteerMotorGearRatio;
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

  private MotorArrangementValue driveArrangement() {
    return switch (constants.DriveMotorType) {
      case TalonFXS_NEO_JST -> MotorArrangementValue.NEO_JST;
      case TalonFXS_VORTEX_JST -> MotorArrangementValue.VORTEX_JST;
      default -> MotorArrangementValue.Disabled;
    };
  }

  private MotorArrangementValue steerArrangement() {
    return switch (constants.SteerMotorType) {
      case TalonFXS_Minion_JST -> MotorArrangementValue.Minion_JST;
      case TalonFXS_NEO_JST -> MotorArrangementValue.NEO_JST;
      case TalonFXS_VORTEX_JST -> MotorArrangementValue.VORTEX_JST;
      case TalonFXS_NEO550_JST -> MotorArrangementValue.NEO550_JST;
      case TalonFXS_Brushed_AB, TalonFXS_Brushed_AC, TalonFXS_Brushed_BC ->
          MotorArrangementValue.Brushed_DC;
      default -> MotorArrangementValue.Disabled;
    };
  }

  private BrushedMotorWiringValue steerBrushedWiring() {
    return switch (constants.SteerMotorType) {
      case TalonFXS_Brushed_AC -> BrushedMotorWiringValue.Leads_A_and_C;
      case TalonFXS_Brushed_BC -> BrushedMotorWiringValue.Leads_B_and_C;
      default -> BrushedMotorWiringValue.Leads_A_and_B;
    };
  }

  private ExternalFeedbackSensorSourceValue feedbackSource() {
    return switch (constants.FeedbackSource) {
      case RemoteCANdiPWM1 -> ExternalFeedbackSensorSourceValue.RemoteCANdiPWM1;
      case FusedCANdiPWM1 -> ExternalFeedbackSensorSourceValue.FusedCANdiPWM1;
      case SyncCANdiPWM1 -> ExternalFeedbackSensorSourceValue.SyncCANdiPWM1;
      default -> throw new IllegalArgumentException(UNSUPPORTED_FEEDBACK);
    };
  }

  private void configureCandi() {
    CANdiConfiguration candiConfig = constants.EncoderInitialConfigs;
    candiConfig.PWM1.AbsoluteSensorOffset = constants.EncoderOffset;
    candiConfig.PWM1.SensorDirection = constants.EncoderInverted;
    candi.getConfigurator().apply(candiConfig);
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
