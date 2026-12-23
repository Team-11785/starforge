package org.team11785.starforge.swerve.sim;

import org.wpilib.math.util.UnitConversions;

/**
 * The sim drive velocity loop's gains. Tuner X has no separate set for simulation.
 *
 * @param kp volts per rad/s of wheel speed error
 * @param kd volt-seconds per rad/s of wheel speed error
 * @param kvVoltSecondsPerRotation volt-seconds per wheel rotation, the units Tuner X uses
 * @param kaVoltSecondsSqPerRotation volts per wheel rot/s², the same units
 */
public record SimDriveGains(
    double kp, double kd, double kvVoltSecondsPerRotation, double kaVoltSecondsSqPerRotation) {
  /**
   * The kV the motor's back-EMF predicts for this gear ratio, so the sim never borrows another
   * robot's kV (Orion's 0.91 is wrong for a 6.12:1 drive, which needs about 0.76).
   *
   * @param kaVoltSecondsSqPerRotation the real robot's kA, so the sim follows no better than it
   *     does
   */
  public static SimDriveGains fromMotorModel(
      DriveMotorModel model, double kp, double kd, double kaVoltSecondsSqPerRotation) {
    return new SimDriveGains(
        kp, kd, model.expectedKvVoltsPerRotPerSec(), kaVoltSecondsSqPerRotation);
  }

  public double kvVoltSecondsPerRadian() {
    return UnitConversions.radiansToRotations(kvVoltSecondsPerRotation);
  }

  public double kaVoltSecondsSqPerRadian() {
    return UnitConversions.radiansToRotations(kaVoltSecondsSqPerRotation);
  }
}
