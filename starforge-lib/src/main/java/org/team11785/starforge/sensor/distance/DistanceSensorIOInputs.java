package org.team11785.starforge.sensor.distance;

import org.littletonrobotics.junction.AutoLog;

/**
 * What a distance sensor reports each loop. {@code valid} means the reading is fresh and inside the
 * sensor's trusted range; a distance with {@code valid} false must not be used.
 */
@AutoLog
public class DistanceSensorIOInputs {
  public double distanceMeters = 0.0;
  public boolean valid = false;
  public boolean connected = false;
  public double signalStrength = 0.0;
}
