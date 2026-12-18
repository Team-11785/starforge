package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;

/**
 * T1: points every module to 0°, lets them settle, then steps them to 90° and grades each module's
 * steer response (settle ≤ 0.120 s, overshoot ≤ 2°). The drive motors stay at zero, so the robot
 * does not move. Results are under Tuning/SteerStep in the log.
 */
public class SteerStepTest extends SequentialCommandGroup {
  private static final Rotation2d START_ANGLE = Rotation2d.kZero;
  private static final Rotation2d STEP_ANGLE = Rotation2d.kCCW_Pi_2;
  private static final double SETTLE_SECONDS = 1.0;
  private static final double MEASURE_SECONDS = 1.0;

  public SteerStepTest(Drive drive) {
    addCommands(
        new PointModules(drive, START_ANGLE, SETTLE_SECONDS),
        new SteerStep(drive, START_ANGLE, STEP_ANGLE, MEASURE_SECONDS));
  }
}
