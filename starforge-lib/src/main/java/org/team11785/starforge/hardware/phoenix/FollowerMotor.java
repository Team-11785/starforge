package org.team11785.starforge.hardware.phoenix;

/** The second motor of a mechanism, or its absence. */
public interface FollowerMotor {
  boolean connected();

  double statorCurrentAmps();

  double temperatureCelsius();
}
