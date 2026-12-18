package org.team11785.starforge.sensor.limit;

import org.littletonrobotics.junction.AutoLog;

/** Whether the switch is pressed (debounced), and the raw DIO level for wiring checks. */
@AutoLog
public class LimitSwitchIOInputs {
  public boolean pressed = false;
  public boolean dioHigh = false;
}
