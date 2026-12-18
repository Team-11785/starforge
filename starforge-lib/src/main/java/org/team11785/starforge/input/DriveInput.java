package org.team11785.starforge.input;

/**
 * What the driver asks the drive for, from any controller. Every axis is in [-1, 1] and seen from
 * the driver's station: x forward, y left, omega counter-clockwise.
 */
public interface DriveInput {
  double forward();

  double left();

  double counterClockwise();
}
