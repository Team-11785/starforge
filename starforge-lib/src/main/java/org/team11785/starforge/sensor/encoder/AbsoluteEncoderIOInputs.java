package org.team11785.starforge.sensor.encoder;

import org.littletonrobotics.junction.AutoLog;

/**
 * What an absolute encoder reports each loop. {@code angleRadians} is on the mechanism side, after
 * the configured offset, ratio, inversion and wrap; {@code rawRotations} is the sensor's own
 * reading, for finding the offset.
 */
@AutoLog
public class AbsoluteEncoderIOInputs {
  public double angleRadians = 0.0;
  public double rawRotations = 0.0;
  public boolean connected = false;
}
