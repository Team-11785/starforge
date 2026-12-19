package org.team11785.starforge.swerve.io.rev;

/**
 * Steer position gains per module radian. The Spark steers with plain PID (no profile), so there is
 * no kV or kA.
 *
 * @param kpVoltsPerRadian volts per radian of angle error
 * @param kdVoltSecondsPerRadian volts per rad/s of angle error change
 */
public record SparkSteerGains(double kpVoltsPerRadian, double kdVoltSecondsPerRadian) {}
