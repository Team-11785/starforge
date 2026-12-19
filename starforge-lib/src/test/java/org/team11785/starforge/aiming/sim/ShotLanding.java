package org.team11785.starforge.aiming.sim;

import edu.wpi.first.math.geometry.Translation2d;
import org.team11785.starforge.aiming.ballistic.FlyingProjectile;
import org.team11785.starforge.aiming.ballistic.ProjectileFlight;
import org.team11785.starforge.simulation.gamepiece.ProjectileStart;

/**
 * Flies a launched piece in plain Java and finds where it comes down through the target's height,
 * so the hit test runs without maple-sim's arena or HAL.
 */
public final class ShotLanding {
  private static final double LONGEST_FLIGHT_SECONDS = 5.0;

  private final ProjectileFlight flight;
  private final double targetHeightMeters;
  private final FlyingProjectile piece = new FlyingProjectile();

  public ShotLanding(ProjectileFlight flight, double targetHeightMeters) {
    this.flight = flight;
    this.targetHeightMeters = targetHeightMeters;
  }

  /**
   * @return where the piece passes the target's height going down, or null if it never does
   */
  public Translation2d landingOf(ProjectileStart start) {
    piece.launch(
        start.fieldPosition().getX(),
        start.fieldPosition().getY(),
        start.heightMeters(),
        start.horizontalVelocityMetersPerSec().getX(),
        start.horizontalVelocityMetersPerSec().getY(),
        start.verticalSpeedMetersPerSec());
    while (piece.timeSeconds() < LONGEST_FLIGHT_SECONDS) {
      double previousX = piece.x();
      double previousY = piece.y();
      double previousZ = piece.z();
      flight.step(piece);
      if (piece.vz() < 0.0 && piece.z() <= targetHeightMeters && previousZ > targetHeightMeters) {
        double fraction = (previousZ - targetHeightMeters) / (previousZ - piece.z());
        return new Translation2d(
            previousX + fraction * (piece.x() - previousX),
            previousY + fraction * (piece.y() - previousY));
      }
    }
    return null;
  }
}
