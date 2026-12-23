package org.team11785.starforge.sensor.limit;

/**
 * A limit switch or hall-effect sensor between a Systemcore DIO's signal and ground.
 *
 * @param channel the DIO
 * @param normallyClosed true for a switch whose contact is closed until pressed (recommended: a cut
 *     wire then reads pressed and the mechanism stops instead of driving through)
 * @param debounceLoops loops in a row a new state must hold before it is reported
 */
public record LimitSwitchConfig(int channel, boolean normallyClosed, int debounceLoops) {}
