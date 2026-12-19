package org.team11785.starforge.aiming;

import edu.wpi.first.math.geometry.Translation2d;

/**
 * What to shoot at, for the current alliance (flip it before passing it in).
 *
 * @param center the target's center on the field
 * @param radiusMeters how far from the center a piece may land and still score
 */
public record ShotTarget(Translation2d center, double radiusMeters) {}
