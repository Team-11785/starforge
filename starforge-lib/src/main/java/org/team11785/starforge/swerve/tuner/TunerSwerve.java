package org.team11785.starforge.swerve.tuner;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.Pigeon2Configuration;
import com.ctre.phoenix6.configs.Pigeon3Configuration;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants;
import com.ctre.phoenix6.swerve.SwerveDrivetrainConstants.PigeonArrangement;
import com.ctre.phoenix6.swerve.SwerveModuleConstants;
import java.util.List;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.swerve.DriveConfig;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.io.phoenix.GyroIOPigeon2;
import org.team11785.starforge.swerve.io.phoenix.GyroIOPigeon3;
import org.team11785.starforge.swerve.io.phoenix.GyroMountPose;
import org.team11785.starforge.swerve.io.phoenix.ModuleIOTalonFX;
import org.team11785.starforge.swerve.sim.DriveMotorModel;
import org.team11785.starforge.swerve.sim.SimDriveGains;
import org.team11785.starforge.swerve.sim.SwerveModuleSimSpec;
import org.team11785.starforge.swerve.steer.SteerControlSpec;
import org.team11785.starforge.swerve.steer.SteerExpoConstants;
import org.team11785.starforge.swerve.steer.SteerGains;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.system.DCMotor;

/**
 * A Phoenix Tuner X generated swerve ({@code TunerConstants}) seen through the library's configs.
 * Any team's generated file plugs in with one constructor call; nothing else reads it.
 *
 * <p>Every module is assumed to be built the same, so the first module's gains, ratios and limits
 * stand for all of them. Per-module values (CAN IDs, encoder offsets, positions) come from each
 * module's own constants.
 */
public class TunerSwerve {
  private final CANBus canBus;
  private final SwerveDrivetrainConstants<?> drivetrain;
  private final double speedAt12VoltsMetersPerSec;
  private final List<
          SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>>
      modules;

  /**
   * @param canBus {@code TunerConstants.kCANBus}
   * @param drivetrain {@code TunerConstants.DrivetrainConstants}
   * @param speedAt12VoltsMetersPerSec {@code TunerConstants.kSpeedAt12Volts.in(MetersPerSecond)}
   * @param modules front left, front right, back left, back right
   */
  public TunerSwerve(
      CANBus canBus,
      SwerveDrivetrainConstants<?> drivetrain,
      double speedAt12VoltsMetersPerSec,
      List<SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>>
          modules) {
    this.canBus = canBus;
    this.drivetrain = drivetrain;
    this.speedAt12VoltsMetersPerSec = speedAt12VoltsMetersPerSec;
    this.modules = modules;
  }

  public CANBus canBus() {
    return canBus;
  }

  public int moduleCount() {
    return modules.size();
  }

  public SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      module(int index) {
    return modules.get(index);
  }

  public DriveConfig driveConfig() {
    SwerveModuleConstants<?, ?, ?> first = firstModule();
    return new DriveConfig(
        moduleTranslations(),
        first.WheelRadius,
        first.DriveMotorGearRatio,
        first.SlipCurrent,
        speedAt12VoltsMetersPerSec);
  }

  /** A Talon FX + CANcoder module IO for one module. */
  public ModuleIO talonFXModuleIO(int index, PhoenixContext phoenix) {
    return new ModuleIOTalonFX(module(index), canBus, phoenix);
  }

  /** A Talon FX + CANcoder module IO for every module, in the order the modules were given. */
  public ModuleIO[] talonFXModuleIOs(PhoenixContext phoenix) {
    ModuleIO[] moduleIOs = new ModuleIO[modules.size()];
    for (int i = 0; i < moduleIOs.length; i++) {
      moduleIOs[i] = talonFXModuleIO(i, phoenix);
    }
    return moduleIOs;
  }

  /**
   * The Pigeon Tuner X set up, a Pigeon 2 or a Pigeon 3, with the mount pose measured on the robot.
   */
  public GyroIO pigeon(GyroMountPose mountPose, PhoenixContext phoenix) {
    return hasPigeon3()
        ? new GyroIOPigeon3(pigeonId(), canBus, pigeon3Configuration(mountPose), phoenix)
        : new GyroIOPigeon2(pigeonId(), canBus, pigeon2Configuration(mountPose), phoenix);
  }

  public int pigeonId() {
    return drivetrain.PigeonId;
  }

  public boolean hasPigeon3() {
    return drivetrain.PigeonType == PigeonArrangement.Pigeon3;
  }

  /** The settings Tuner X generated (a fresh default when it made none), with the mount. */
  public Pigeon2Configuration pigeon2Configuration(GyroMountPose mountPose) {
    Pigeon2Configuration configuration =
        drivetrain.PigeonConfigs instanceof Pigeon2Configuration generated
            ? generated
            : new Pigeon2Configuration();
    return configuration.withMountPose(mountPose.toMountPoseConfigs());
  }

  /** The settings Tuner X generated (a fresh default when it made none), with the mount. */
  public Pigeon3Configuration pigeon3Configuration(GyroMountPose mountPose) {
    Pigeon3Configuration configuration =
        drivetrain.PigeonConfigs instanceof Pigeon3Configuration generated
            ? generated
            : new Pigeon3Configuration();
    return configuration.withMountPose(mountPose.toMountPoseConfigs());
  }

  /** The steer gains and Expo profile the real Talons run, for the sim. */
  public SteerControlSpec steerControlSpec() {
    Slot0Configs gains = firstModule().SteerMotorGains;
    return new SteerControlSpec(
        SteerGains.fromPhoenixPerRotation(gains.kP, gains.kD, gains.kS, gains.kV, gains.kA),
        SteerExpoConstants.limitsPerRadian(firstModule().SteerMotorGearRatio),
        gains.kV);
  }

  /**
   * The module as maple-sim builds it. Tuner X does not say which motors are fitted, so the robot
   * names them.
   */
  public SwerveModuleSimSpec moduleSimSpec(DCMotor driveMotor, DCMotor steerMotor) {
    SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration> first =
        firstModule();
    return new SwerveModuleSimSpec(
        driveMotor,
        steerMotor,
        first.DriveMotorGearRatio,
        first.SteerMotorGearRatio,
        first.DriveFrictionVoltage,
        first.SteerFrictionVoltage,
        first.WheelRadius,
        first.SlipCurrent,
        supplyLimitAmps(first.DriveMotorInitialConfigs.CurrentLimits),
        first.SteerMotorInitialConfigs.CurrentLimits.StatorCurrentLimit);
  }

  private static double supplyLimitAmps(CurrentLimitsConfigs limits) {
    return limits.SupplyCurrentLimitEnable
        ? limits.SupplyCurrentLimit
        : SwerveModuleSimSpec.NO_SUPPLY_LIMIT;
  }

  /**
   * The drive motor model with the robot's mass shared over the modules. Tuner X does not say which
   * motor is fitted or what the robot weighs, so the robot passes them.
   *
   * @param wheelInertiaKgMetersSquared the wheel, gears and rotor seen at the wheel
   */
  public DriveMotorModel driveMotorModel(
      DCMotor driveMotor, double robotMassKilograms, double wheelInertiaKgMetersSquared) {
    SwerveModuleConstants<?, ?, ?> first = firstModule();
    return DriveMotorModel.forRobot(
        driveMotor,
        first.DriveMotorGearRatio,
        first.WheelRadius,
        robotMassKilograms,
        modules.size(),
        wheelInertiaKgMetersSquared);
  }

  /**
   * The sim drive loop's gains with kV from the motor model at this drivetrain's gear ratio and kA
   * from the real robot's drive Slot0, which must be a voltage gain: with torque-current drive
   * output Slot0's kA is in amps and does not fit the sim.
   *
   * @param kp volts per rad/s of wheel speed error
   * @param kd volt-seconds per rad/s of wheel speed error
   */
  public SimDriveGains simDriveGains(
      DCMotor driveMotor,
      double robotMassKilograms,
      double wheelInertiaKgMetersSquared,
      double kp,
      double kd) {
    return SimDriveGains.fromMotorModel(
        driveMotorModel(driveMotor, robotMassKilograms, wheelInertiaKgMetersSquared),
        kp,
        kd,
        firstModule().DriveMotorGains.kA);
  }

  /**
   * The drive Slot0 gains and the sim drive friction next to the motor model. Call {@link
   * DriveFeedforwardCheck#report()} once at startup.
   */
  public DriveFeedforwardCheck driveFeedforwardCheck(DriveMotorModel model) {
    SwerveModuleConstants<?, ?, ?> first = firstModule();
    Slot0Configs gains = first.DriveMotorGains;
    return new DriveFeedforwardCheck(
        gains.kS, gains.kV, gains.kA, first.DriveFrictionVoltage, model);
  }

  private SwerveModuleConstants<TalonFXConfiguration, TalonFXConfiguration, CANcoderConfiguration>
      firstModule() {
    return modules.get(0);
  }

  private Translation2d[] moduleTranslations() {
    Translation2d[] translations = new Translation2d[modules.size()];
    for (int i = 0; i < translations.length; i++) {
      SwerveModuleConstants<?, ?, ?> constants = modules.get(i);
      translations[i] = new Translation2d(constants.LocationX, constants.LocationY);
    }
    return translations;
  }
}
