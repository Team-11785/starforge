package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.hardware.phoenix.NoFollower;

/** A Spark mechanism with a single motor. Reports as connected so it never raises an alert. */
public class NoSparkFollower extends NoFollower implements SparkFollowerMotor {
  @Override
  public void sample() {}
}
