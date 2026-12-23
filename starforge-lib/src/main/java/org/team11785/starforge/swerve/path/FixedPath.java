package org.team11785.starforge.swerve.path;

/** The same path whichever alliance the robot is on. */
public record FixedPath(DrivePath path) implements PathSource {}
