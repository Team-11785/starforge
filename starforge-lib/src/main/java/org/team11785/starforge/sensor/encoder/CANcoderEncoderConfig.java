package org.team11785.starforge.sensor.encoder;

/**
 * A CANcoder read by the Systemcore (not fused into a Talon).
 *
 * @param busName the CAN bus name ("can_s0" to "can_s4", or a CANivore name)
 * @param encoder the CAN id as {@code channel}, plus offset, ratio, inversion and wrap; the
 *     CANcoder itself keeps its factory offset and direction
 */
public record CANcoderEncoderConfig(String busName, AbsoluteEncoderConfig encoder) {}
