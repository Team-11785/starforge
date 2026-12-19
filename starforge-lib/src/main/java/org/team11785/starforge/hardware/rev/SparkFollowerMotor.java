package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.hardware.phoenix.FollowerMotor;

/**
 * A Spark mechanism's second motor, or its absence. Spark readings are not refreshed in a shared
 * call like Phoenix signals, so the group asks it to read once per loop.
 */
public interface SparkFollowerMotor extends FollowerMotor {
  void sample();
}
