package org.team11785.starforge.simulation.gamepiece;

import org.ironmaple.simulation.gamepieces.GamePieceOnFieldSimulation.GamePieceInfo;
import org.ironmaple.simulation.gamepieces.GamePieceProjectile;

/**
 * A projectile of one game-piece type that becomes a piece on the field again when it lands, with
 * no scoring target.
 */
public class PlainProjectileFactory implements ProjectileFactory {
  private final GamePieceInfo pieceInfo;

  /**
   * @param pieceInfo the season's piece, e.g. the arena's coral or fuel info
   */
  public PlainProjectileFactory(GamePieceInfo pieceInfo) {
    this.pieceInfo = pieceInfo;
  }

  @Override
  public GamePieceProjectile create(ProjectileStart start) {
    return new GamePieceProjectile(
            pieceInfo,
            start.fieldPosition(),
            start.horizontalVelocityMetersPerSec(),
            start.heightMeters(),
            start.verticalSpeedMetersPerSec(),
            start.orientation())
        .enableBecomesGamePieceOnFieldAfterTouchGround();
  }
}
