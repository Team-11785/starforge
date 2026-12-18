package org.team11785.starforge.mechanism.roller.io;

/**
 * When a distance reading means a piece is there.
 *
 * @param thresholdMeters a piece is seen when the distance drops below this
 * @param hysteresisMeters once seen, the distance must rise past threshold + hysteresis to clear
 * @param debounceLoops how many loops in a row the new state must hold before it is reported
 */
public record DistancePieceSettings(
    double thresholdMeters, double hysteresisMeters, int debounceLoops) {}
