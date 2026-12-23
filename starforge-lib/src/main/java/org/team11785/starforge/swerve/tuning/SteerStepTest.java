package org.team11785.starforge.swerve.tuning;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;
import org.wpilib.command2.SequentialCommandGroup;
import org.wpilib.math.geometry.Rotation2d;

/**
 * T1: points every module to 0°, lets them settle, then steps them to 90° and grades each module's
 * steer response (settle ≤ 0.120 s, overshoot ≤ 2°). The drive motors stay at zero, so the robot
 * does not move. Results are under Tuning/SteerStep in the log.
 */
public class SteerStepTest extends SequentialCommandGroup {
  private static final Rotation2d START_ANGLE = Rotation2d.ZERO;
  private static final Rotation2d STEP_ANGLE = Rotation2d.CCW_PI_2;
  private static final double SETTLE_SECONDS = 1.0;
  private static final double MEASURE_SECONDS = 1.0;

  public SteerStepTest(Drive drive) {
    addCommands(
        new PointModules(drive, START_ANGLE, SETTLE_SECONDS),
        new SteerStep(drive, START_ANGLE, STEP_ANGLE, MEASURE_SECONDS));
  }
}
