package org.team11785.starforge.swerve.io.rev;

import edu.wpi.first.math.geometry.Translation2d;

/**
 * One module's ids and offsets.
 *
 * @param cancoderId the CANcoder id, ignored with a data-port encoder
 * @param encoderOffsetRotations added to the raw absolute reading so 0 points the wheel forward
 * @param location from the robot center, meters
 */
public record SparkModuleConstants(
    int driveId,
    int steerId,
    int cancoderId,
    boolean driveInverted,
    double encoderOffsetRotations,
    Translation2d location) {
  private static final int NO_CANCODER = -1;

  /** A MAXSwerve-style module whose absolute encoder is on the steer Spark. */
  public static SparkModuleConstants dataPort(
      int driveId,
      int steerId,
      boolean driveInverted,
      double encoderOffsetRotations,
      Translation2d location) {
    return new SparkModuleConstants(
        driveId, steerId, NO_CANCODER, driveInverted, encoderOffsetRotations, location);
  }
}
