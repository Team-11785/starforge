package org.team11785.starforge.sensor.limit;

/**
 * Where a simulated switch sits on a mechanism.
 *
 * @param triggerPosition where it closes, in mechanism units
 * @param hysteresis how far back the mechanism must move before it opens again
 * @param side which way from the trigger it is pressed
 */
public record SimSwitchPlacement(double triggerPosition, double hysteresis, SwitchSide side) {}
