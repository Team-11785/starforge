package org.team11785.starforge.swerve.path.command;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.swerve.path.DrivePath;
import org.team11785.starforge.swerve.path.PathFollower;

/** Logs a path under {@code Path/}: the whole curve once, and how well the robot follows it. */
final class PathLog {
  private static final String DRAWING = "Path/Drawing";
  private static final String DURATION = "Path/DurationSeconds";
  private static final String TARGET = "Path/Target";
  private static final String ERROR = "Path/ErrorMeters";
  private static final String SECONDS_LEFT = "Path/SecondsLeft";

  private PathLog() {}

  static void writeStart(DrivePath path) {
    Logger.recordOutput(DRAWING, path.drawing());
    Logger.recordOutput(DURATION, path.durationSeconds());
  }

  static void write(PathFollower follower) {
    Logger.recordOutput(TARGET, follower.target());
    Logger.recordOutput(ERROR, follower.errorMeters());
    Logger.recordOutput(SECONDS_LEFT, follower.secondsLeft());
  }
}
