package org.team11785.starforge.mechanism.roller.io;

/**
 * A CANrange that sees a game piece.
 *
 * @param busName the CAN bus name ("can_s0" to "can_s4", or a CANivore name)
 * @param canId the CANrange's id
 * @param proximityThresholdMeters a piece is seen when it is closer than this
 * @param proximityHysteresisMeters how far past the threshold it must move to change state
 */
public record CANrangeConfig(
    String busName, int canId, double proximityThresholdMeters, double proximityHysteresisMeters) {}
