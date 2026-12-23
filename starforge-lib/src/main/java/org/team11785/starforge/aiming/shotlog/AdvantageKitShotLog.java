package org.team11785.starforge.aiming.shotlog;

import org.littletonrobotics.junction.Logger;

/**
 * Logs each shot under {@code Aiming/Shot/}. AdvantageKit writes a value only when it changes, so
 * the shot number is what marks a new shot; {@code starforge shotmap} reads the other keys at the
 * moment the number changes.
 */
public class AdvantageKitShotLog implements ShotLog {
  private static final String NUMBER = "Aiming/Shot/Number";
  private static final String DISTANCE = "Aiming/Shot/DistanceMeters";
  private static final String FLYWHEEL = "Aiming/Shot/FlywheelRadPerSec";
  private static final String HOOD = "Aiming/Shot/HoodRadians";
  private static final String AIM_ERROR = "Aiming/Shot/AimErrorRadians";
  private static final String ROBOT_SPEED = "Aiming/Shot/RobotSpeedMetersPerSec";
  private static final String OUTCOME_NUMBER = "Aiming/Shot/OutcomeNumber";
  private static final String OUTCOME = "Aiming/Shot/Outcome";

  @Override
  public void shot(int number, ShotMoment moment) {
    Logger.recordOutput(NUMBER, number);
    Logger.recordOutput(DISTANCE, moment.distanceMeters());
    Logger.recordOutput(FLYWHEEL, moment.flywheelRadiansPerSecond());
    Logger.recordOutput(HOOD, moment.hoodRadians());
    Logger.recordOutput(AIM_ERROR, moment.aimErrorRadians());
    Logger.recordOutput(ROBOT_SPEED, moment.robotSpeedMetersPerSec());
  }

  @Override
  public void outcome(int number, ShotOutcome outcome) {
    Logger.recordOutput(OUTCOME_NUMBER, number);
    Logger.recordOutput(OUTCOME, outcome.name());
  }
}
