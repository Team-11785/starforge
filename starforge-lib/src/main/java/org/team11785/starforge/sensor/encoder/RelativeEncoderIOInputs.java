package org.team11785.starforge.sensor.encoder;

import org.littletonrobotics.junction.AutoLog;

/** What a relative encoder reports each loop, in mechanism units (m or rad) and units/s. */
@AutoLog
public class RelativeEncoderIOInputs {
  public double position = 0.0;
  public double velocity = 0.0;
}
