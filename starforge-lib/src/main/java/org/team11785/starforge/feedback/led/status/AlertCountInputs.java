package org.team11785.starforge.feedback.led.status;

import org.littletonrobotics.junction.AutoLog;

/** How many error and warning alerts were active this loop. */
@AutoLog
public class AlertCountInputs {
  public int errors = 0;
  public int warnings = 0;
}
