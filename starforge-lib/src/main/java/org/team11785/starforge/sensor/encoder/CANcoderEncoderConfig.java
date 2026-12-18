package org.team11785.starforge.sensor.encoder;

/**
 * A CANcoder read by the roboRIO (not fused into a Talon).
 *
 * @param busName the CAN bus name ("rio" or a CANivore name)
 * @param encoder the CAN id as {@code channel}, plus offset, ratio, inversion and wrap; the
 *     CANcoder itself keeps its factory offset and direction
 */
public record CANcoderEncoderConfig(String busName, AbsoluteEncoderConfig encoder) {}
