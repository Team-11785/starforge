package org.team11785.starforge.aiming.ballistic;

/**
 * Where the piece leaves and where it must arrive, and how flywheel speed becomes exit speed.
 *
 * @param exitHeightMeters the launcher's exit above the carpet
 * @param targetHeightMeters the target's opening above the carpet
 * @param exitSpeedPerFlywheelSpeed meters per second of exit speed per radian per second of
 *     flywheel: the wheel radius times the fraction of surface speed the piece keeps (about 0.5 for
 *     a wheel against a hood); measure it, it is the least certain number here
 */
public record LaunchGeometry(
    double exitHeightMeters, double targetHeightMeters, double exitSpeedPerFlywheelSpeed) {}
