package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedStatus;

/**
 * Wires the robot-wide states (error, brownout, low battery, endgame, disabled, ready) into an
 * {@link LedStatus} on the given segments, or on every segment when none is given. Construct once;
 * the arbiter then updates the sources every loop, the alert counts and battery first so every
 * status reads this loop's values. Pass {@link LoggedAlertCounts} and {@link LoggedBatteryMonitor}
 * so replay shows the same states.
 */
public final class RobotStatusLeds {
  private RobotStatusLeds() {}

  public static void install(
      LedStatus leds, DefaultLedStates states, RobotStatusInputs inputs, LedSegment... segments) {
    leds.addSource(inputs.alerts());
    leds.addSource(inputs.battery());
    leds.addSource(new ErrorAlertStatus(inputs.alerts(), leds.request(states.error(), segments)));
    leds.addSource(
        new BatteryStatus(
            inputs.battery(),
            inputs.match(),
            leds.request(states.brownout(), segments),
            leds.request(states.lowBattery(), segments),
            inputs.lowRestingVolts()));
    leds.addSource(new EndgameStatus(inputs.endgame(), leds.request(states.endgame(), segments)));
    leds.addSource(
        new DisabledStatus(
            inputs.match(),
            inputs.alerts(),
            requestsFor(leds, states.disabled(), segments),
            requestsFor(leds, states.ready(), segments)));
  }

  private static AllianceRequests requestsFor(
      LedStatus leds, AllianceStates states, LedSegment[] segments) {
    return new AllianceRequests(
        leds.request(states.red(), segments),
        leds.request(states.blue(), segments),
        leds.request(states.unknown(), segments));
  }
}
