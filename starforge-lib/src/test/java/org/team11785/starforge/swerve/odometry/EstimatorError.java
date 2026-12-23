package org.team11785.starforge.swerve.odometry;

/** Root-mean-square pose error over a trial. */
record EstimatorError(double centimeters, double degrees) {}
