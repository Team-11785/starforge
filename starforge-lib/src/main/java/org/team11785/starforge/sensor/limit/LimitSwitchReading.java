package org.team11785.starforge.sensor.limit;

import org.team11785.starforge.sensor.LoopDebouncer;

/** Turns the raw DIO level into a debounced pressed state. */
public class LimitSwitchReading {
  private static final boolean RELEASED_AT_BOOT = false;

  private final boolean normallyClosed;
  private final LoopDebouncer debouncer;

  public LimitSwitchReading(LimitSwitchConfig config) {
    normallyClosed = config.normallyClosed();
    debouncer = new LoopDebouncer(config.debounceLoops(), RELEASED_AT_BOOT);
  }

  public void fill(LimitSwitchIOInputs inputs, boolean dioHigh) {
    inputs.dioHigh = dioHigh;
    inputs.pressed = debouncer.update(LimitSwitchWiring.pressed(dioHigh, normallyClosed));
  }
}
