package org.team11785.starforge.simulation.gamepiece;

import org.ironmaple.simulation.gamepieces.GamePieceProjectile;

/**
 * Makes the maple-sim projectile for a launched piece. {@link PlainProjectileFactory} fits any
 * season; a robot can supply its own to add the season's scoring target or touch-ground behavior.
 */
public interface ProjectileFactory {
  GamePieceProjectile create(ProjectileStart start);
}
