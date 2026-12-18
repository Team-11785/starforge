package org.team11785.starforge.vision;

/** How fast the robot is turning. Frames taken while spinning fast are smeared. */
public interface YawRateSource {
  double yawRateRadPerSec();
}
