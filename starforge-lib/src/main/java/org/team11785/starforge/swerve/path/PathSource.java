package org.team11785.starforge.swerve.path;

/** Picks the path to drive at the moment the auto starts. */
public interface PathSource {
  DrivePath path();
}
