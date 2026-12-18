package org.team11785.starforge.swerve.pathplanner;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.config.ModuleConfig;
import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;
import com.pathplanner.lib.pathfinding.Pathfinding;
import com.pathplanner.lib.util.PathPlannerLogging;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.DriveConfig;

/**
 * Connects PathPlanner to the drive. Each callback PathPlanner needs is a small named class in this
 * package. Call {@link #configure} once, before building the auto chooser.
 */
public final class PathPlannerSetup {
  private static final double NO_GAIN = 0.0;
  private static final int MOTORS_PER_MODULE = 1;

  private PathPlannerSetup() {}

  public static void configure(Drive drive, DriveConfig driveConfig, PathPlannerSettings settings) {
    AutoBuilder.configure(
        new DrivePoseSupplier(drive),
        new DrivePoseReset(drive),
        new DriveSpeedsSupplier(drive),
        new DriveSpeedsOutput(drive),
        new PPHolonomicDriveController(
            new PIDConstants(settings.translationKp(), NO_GAIN, NO_GAIN),
            new PIDConstants(settings.rotationKp(), NO_GAIN, NO_GAIN)),
        robotConfig(driveConfig, settings),
        new RedAllianceCheck(),
        drive);
    Pathfinding.setPathfinder(new LocalADStarAK());
    PathPlannerLogging.setLogActivePathCallback(new ActivePathLogger());
    PathPlannerLogging.setLogTargetPoseCallback(new TargetPoseLogger());
  }

  private static RobotConfig robotConfig(DriveConfig driveConfig, PathPlannerSettings settings) {
    return new RobotConfig(
        settings.robotMassKilograms(),
        settings.momentOfInertiaKgMetersSquared(),
        new ModuleConfig(
            driveConfig.wheelRadiusMeters(),
            driveConfig.maxLinearSpeedMetersPerSec(),
            settings.wheelCoefficientOfFriction(),
            settings.driveMotor().withReduction(driveConfig.driveGearRatio()),
            driveConfig.slipCurrentAmps(),
            MOTORS_PER_MODULE),
        driveConfig.moduleTranslations());
  }
}
