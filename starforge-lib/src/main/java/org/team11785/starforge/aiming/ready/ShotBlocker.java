package org.team11785.starforge.aiming.ready;

/** Why the robot may not shoot yet; logged as {@code Aiming/BlockedBy}. */
public enum ShotBlocker {
  NONE,
  OUT_OF_RANGE,
  FLYWHEEL,
  HOOD,
  AIM,
  ROBOT_SPEED,
  ROBOT_ACCELERATION,
  SETTLING
}
