package org.team11785.starforge.swerve.sim;

import org.wpilib.math.util.UnitConversions;

/**
 * The sim drive velocity loop's gains. Tuner X has no separate set for simulation.
 *
 * @param kp volts per rad/s of wheel speed error
 * @param kd volt-seconds per rad/s of wheel speed error
 * @param kvVoltSecondsPerRotation volt-seconds per wheel rotation, the units Tuner X uses
 */
public record SimDriveGains(double kp, double kd, double kvVoltSecondsPerRotation) {
  /**
   * The kV the motor's back-EMF predicts for this gear ratio, so the sim never borrows another
   * robot's kV (Orion's 0.91 is wrong for a 6.12:1 drive, which needs about 0.76).
   */
  public static SimDriveGains fromMotorModel(DriveMotorModel model, double kp, double kd) {
    return new SimDriveGains(kp, kd, model.expectedKvVoltsPerRotPerSec());
  }

  public double kvVoltSecondsPerRadian() {
    return 1.0 / UnitConversions.rotationsToRadians(1.0 / kvVoltSecondsPerRotation);
  }
}
