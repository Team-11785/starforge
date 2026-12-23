package org.team11785.starforge.swerve.sim;

import static org.wpilib.units.Units.KilogramSquareMeters;
import static org.wpilib.units.Units.Kilograms;
import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.Volts;

import org.ironmaple.simulation.drivesims.SwerveDriveSimulation;
import org.ironmaple.simulation.drivesims.configs.DriveTrainSimulationConfig;
import org.ironmaple.simulation.drivesims.configs.SwerveModuleSimulationConfig;
import org.wpilib.math.geometry.Pose2d;

/**
 * Builds the maple-sim drivetrain from the same module constants the real robot uses, plus the body
 * measurements in {@link ChassisPhysics}. Put it on a field with {@link SimulatedField}.
 */
public final class MapleDrivetrainFactory {
  private static final String STEER_MODEL_REPORT =
      "Steer model: motor kV %.3f V/(rot/s), configured kV %.3f V/(rot/s), sim inertia %.4f kg*m^2%n";

  /**
   * Speed lost per second to rolling, as a share of the speed. maple-sim's swerve uses 1.4, which
   * brakes a cruising robot at 5 m/s² on top of the friction its modules already have, and costs it
   * a fifth of its top speed. This is maple-sim's figure for every other drivetrain.
   */
  private static final double ROLLING_DRAG_PER_SEC = 0.1;

  private MapleDrivetrainFactory() {}

  public static SwerveDriveSimulation create(MapleDrivetrainSpec spec, Pose2d startPose) {
    SwerveModuleSimSpec module = spec.module();
    SteerMotorModel steerMotor = new SteerMotorModel(module.steerMotor(), module.steerGearRatio());
    double steerInertia =
        steerMotor.inertiaFromKaOr(
            spec.measuredSteerKaVoltsPerRotPerSecSq(),
            spec.chassis().steerInertiaKgMetersSquared());
    printSteerModel(steerMotor, spec.steer().configuredKvVoltsPerRotPerSec(), steerInertia);
    SwerveDriveSimulation drivetrain =
        new SwerveDriveSimulation(drivetrainConfig(spec, steerInertia), startPose);
    drivetrain.setLinearDamping(ROLLING_DRAG_PER_SEC);
    drivetrain.setAngularDamping(ROLLING_DRAG_PER_SEC);
    return drivetrain;
  }

  /** The motor model's kV next to the configured one: far apart means a wrong ratio or motor. */
  private static void printSteerModel(
      SteerMotorModel steerMotor, double configuredKv, double steerInertia) {
    System.out.printf(
        STEER_MODEL_REPORT, steerMotor.expectedKvVoltsPerRotPerSec(), configuredKv, steerInertia);
  }

  private static DriveTrainSimulationConfig drivetrainConfig(
      MapleDrivetrainSpec spec, double steerInertia) {
    ChassisPhysics chassis = spec.chassis();
    return DriveTrainSimulationConfig.Default()
        .withRobotMass(Kilograms.of(chassis.massKilograms()))
        .withBumperSize(
            Meters.of(chassis.bumperLengthMeters()), Meters.of(chassis.bumperWidthMeters()))
        .withCustomModuleTranslations(spec.drive().moduleTranslations())
        .withSwerveModule(moduleConfig(spec.module(), chassis, steerInertia))
        .withGyro(spec.gyro());
  }

  private static SwerveModuleSimulationConfig moduleConfig(
      SwerveModuleSimSpec module, ChassisPhysics chassis, double steerInertia) {
    return new SwerveModuleSimulationConfig(
        module.driveMotor(),
        module.steerMotor(),
        module.driveGearRatio(),
        module.steerGearRatio(),
        Volts.of(module.driveFrictionVolts()),
        Volts.of(module.steerFrictionVolts()),
        Meters.of(module.wheelRadiusMeters()),
        KilogramSquareMeters.of(steerInertia),
        chassis.wheelCoefficientOfFriction());
  }
}
