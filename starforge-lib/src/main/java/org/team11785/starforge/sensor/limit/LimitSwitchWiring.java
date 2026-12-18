package org.team11785.starforge.sensor.limit;

/**
 * The roboRIO pulls every DIO high; a closed switch pulls it to ground. A normally-open switch is
 * pressed when the line is low; a normally-closed one when it is high, which is also what a cut
 * wire reads.
 */
public final class LimitSwitchWiring {
  private LimitSwitchWiring() {}

  public static boolean pressed(boolean dioHigh, boolean normallyClosed) {
    return normallyClosed ? dioHigh : !dioHigh;
  }
}
