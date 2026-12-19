package org.team11785.starforge.aiming;

import edu.wpi.first.math.geometry.Pose2d;

/**
 * Strategy: what the shooter is doing now, for the ready gate. {@code TurretShotMeasurements} reads
 * a turret, flywheel and hood; {@code DriveShotMeasurements} a fixed shooter aimed by the drive.
 */
public interface ShotMeasurements {
  double flywheelRadiansPerSecond();

  double hoodRadians();

  /** The field direction a shot would leave toward right now. */
  double aimFieldRadians(Pose2d robot);
}
