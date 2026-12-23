package org.team11785.starforge.swerve.tuning;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;
import org.team11785.starforge.tuning.DistanceFromStart;
import org.wpilib.command2.SequentialCommandGroup;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.tunable.Tunables;

/**
 * T3: wheel radius by tape measure. Works without a gyro, unlike the spin routine.
 *
 * <ol>
 *   <li>Mark the floor at the robot's front bumper.
 *   <li>Run it: the modules point forward, then the robot drives straight slowly until odometry
 *       says it covered the target distance, and stops.
 *   <li>Tape the real distance and type it into Tuning/WheelRadiusTape/MeasuredDistanceMeters while
 *       still enabled.
 *   <li>Read Tuning/WheelRadiusTape/CorrectedWheelRadiusMeters and put it in TunerConstants.
 * </ol>
 */
public class WheelRadiusTapeTest extends SequentialCommandGroup {
  private static final String TUNABLE_PREFIX = "Tuning/WheelRadiusTape/";
  private static final double DEFAULT_SPEED_METERS_PER_SEC = 0.5;
  private static final double DEFAULT_TARGET_DISTANCE_METERS = 3.0;
  private static final double ORIENT_SECONDS = 1.0;

  public WheelRadiusTapeTest(Drive drive) {
    DistanceFromStart distanceFromStart = new DistanceFromStart();
    addCommands(
        new PointModules(drive, Rotation2d.ZERO, ORIENT_SECONDS),
        new DriveStraightDistance(
            drive,
            Tunables.addDouble(TUNABLE_PREFIX + "SpeedMetersPerSec", DEFAULT_SPEED_METERS_PER_SEC),
            Tunables.addDouble(
                TUNABLE_PREFIX + "TargetDistanceMeters", DEFAULT_TARGET_DISTANCE_METERS),
            distanceFromStart),
        new ReportWheelRadiusCorrection(
            drive,
            distanceFromStart,
            Tunables.addDouble(TUNABLE_PREFIX + "MeasuredDistanceMeters", 0.0)));
  }
}
