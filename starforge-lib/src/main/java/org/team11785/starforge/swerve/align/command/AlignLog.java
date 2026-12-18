package org.team11785.starforge.swerve.align.command;

import edu.wpi.first.math.trajectory.TrapezoidProfile;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.align.DriveToPoseController;

/**
 * Logs a drive-to-pose under {@code Align/}: {@code Goal}, {@code Error/DistanceMeters}, {@code
 * Error/HeadingRadians}, {@code AtGoal} and {@code ProfileState/*} (the distance and heading
 * setpoints the robot is following).
 */
public final class AlignLog {
  private static final String GOAL = "Align/Goal";
  private static final String ERROR_DISTANCE = "Align/Error/DistanceMeters";
  private static final String ERROR_HEADING = "Align/Error/HeadingRadians";
  private static final String AT_GOAL = "Align/AtGoal";
  private static final String PROFILE_DISTANCE = "Align/ProfileState/DistanceMeters";
  private static final String PROFILE_SPEED = "Align/ProfileState/DistanceRateMetersPerSec";
  private static final String PROFILE_HEADING = "Align/ProfileState/HeadingRadians";
  private static final String PROFILE_TURN_RATE = "Align/ProfileState/TurnRateRadPerSec";

  private AlignLog() {}

  public static void write(DriveToPoseController controller) {
    Logger.recordOutput(GOAL, controller.goal());
    Logger.recordOutput(ERROR_DISTANCE, controller.distanceErrorMeters());
    Logger.recordOutput(ERROR_HEADING, controller.headingErrorRadians());
    Logger.recordOutput(AT_GOAL, controller.atGoal());
    writeProfile(controller.distanceSetpoint(), controller.headingSetpoint());
  }

  private static void writeProfile(
      TrapezoidProfile.State distance, TrapezoidProfile.State heading) {
    Logger.recordOutput(PROFILE_DISTANCE, distance.position);
    Logger.recordOutput(PROFILE_SPEED, distance.velocity);
    Logger.recordOutput(PROFILE_HEADING, heading.position);
    Logger.recordOutput(PROFILE_TURN_RATE, heading.velocity);
  }
}
