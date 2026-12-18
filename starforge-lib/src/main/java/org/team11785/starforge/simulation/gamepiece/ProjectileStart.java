package org.team11785.starforge.simulation.gamepiece;

import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation2d;

/**
 * Where and how fast a launched piece starts, on the field, in the form maple-sim's {@code
 * GamePieceProjectile} takes.
 *
 * @param fieldPosition where it leaves the robot, meters
 * @param horizontalVelocityMetersPerSec the robot's own motion included
 * @param orientation only for drawing the piece in flight
 */
public record ProjectileStart(
    Translation2d fieldPosition,
    Translation2d horizontalVelocityMetersPerSec,
    double heightMeters,
    double verticalSpeedMetersPerSec,
    Rotation3d orientation) {}
