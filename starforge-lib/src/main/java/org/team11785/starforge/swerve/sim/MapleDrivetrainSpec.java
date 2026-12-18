package org.team11785.starforge.swerve.sim;

import java.util.function.Supplier;
import org.ironmaple.simulation.drivesims.GyroSimulation;
import org.team11785.starforge.swerve.DriveConfig;
import org.team11785.starforge.swerve.steer.SteerControlSpec;

/**
 * Everything maple-sim needs to build the drivetrain body.
 *
 * @param measuredSteerKaVoltsPerRotPerSecSq steer kA from SysId; zero or less keeps {@link
 *     ChassisPhysics#steerInertiaKgMetersSquared()}
 * @param gyro maple-sim's gyro model, for example {@code COTS.ofPigeon2()}
 */
public record MapleDrivetrainSpec(
    DriveConfig drive,
    SwerveModuleSimSpec module,
    SteerControlSpec steer,
    ChassisPhysics chassis,
    double measuredSteerKaVoltsPerRotPerSecSq,
    Supplier<GyroSimulation> gyro) {}
