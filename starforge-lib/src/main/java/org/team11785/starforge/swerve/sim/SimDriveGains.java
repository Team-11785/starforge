package org.team11785.starforge.swerve.sim;

import edu.wpi.first.math.util.Units;

/**
 * The sim drive velocity loop's gains. Tuner X has no separate set for simulation.
 *
 * @param kp volts per rad/s of wheel speed error
 * @param kd volt-seconds per rad/s of wheel speed error
 * @param kvVoltSecondsPerRotation volt-seconds per wheel rotation, the units Tuner X uses
 */
public record SimDriveGains(double kp, double kd, double kvVoltSecondsPerRotation) {
  public double kvVoltSecondsPerRadian() {
    return 1.0 / Units.rotationsToRadians(1.0 / kvVoltSecondsPerRotation);
  }
}
