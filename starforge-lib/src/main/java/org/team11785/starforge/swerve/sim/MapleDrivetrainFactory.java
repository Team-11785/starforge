package org.team11785.starforge.swerve.sim;

import static edu.wpi.first.units.Units.KilogramSquareMeters;
import static edu.wpi.first.units.Units.Kilograms;
import static edu.wpi.first.units.Units.Meters;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.math.geometry.Pose2d;
import org.ironmaple.simulation.drivesims.SwerveDriveSimulation;
import org.ironmaple.simulation.drivesims.configs.DriveTrainSimulationConfig;
import org.ironmaple.simulation.drivesims.configs.SwerveModuleSimulationConfig;

/**
 * Builds the maple-sim drivetrain from the same module constants the real robot uses, plus the body
 * measurements in {@link ChassisPhysics}. Put it on a field with {@link SimulatedField}.
 */
public final class MapleDrivetrainFactory {
  private static final String STEER_MODEL_REPORT =
      "Steer model: motor kV %.3f V/(rot/s), configured kV %.3f V/(rot/s), sim inertia %.4f kg*m^2%n";

  private MapleDrivetrainFactory() {}

  public static SwerveDriveSimulation create(MapleDrivetrainSpec spec, Pose2d startPose) {
    SwerveModuleSimSpec module = spec.module();
    SteerMotorModel steerMotor = new SteerMotorModel(module.steerMotor(), module.steerGearRatio());
    double steerInertia =
        steerMotor.inertiaFromKaOr(
            spec.measuredSteerKaVoltsPerRotPerSecSq(),
            spec.chassis().steerInertiaKgMetersSquared());
    printSteerModel(steerMotor, spec.steer().configuredKvVoltsPerRotPerSec(), steerInertia);
    return new SwerveDriveSimulation(drivetrainConfig(spec, steerInertia), startPose);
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
