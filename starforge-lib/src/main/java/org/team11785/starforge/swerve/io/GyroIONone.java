package org.team11785.starforge.swerve.io;

/**
 * A gyro that is not there: none fitted, no gyro model in sim, or replay (where the values come
 * from the log instead). It always reports "not connected".
 */
public class GyroIONone implements GyroIO {}
