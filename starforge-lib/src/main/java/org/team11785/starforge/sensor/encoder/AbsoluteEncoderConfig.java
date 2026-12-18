package org.team11785.starforge.sensor.encoder;

/**
 * An absolute encoder and how its reading maps to the mechanism.
 *
 * @param channel the DIO, analog input or CAN id
 * @param offsetRotations the raw reading, in sensor rotations, when the mechanism is at 0 (a pivot
 *     horizontal)
 * @param sensorToMechanismRatio sensor rotations per mechanism rotation: 1 on the arm shaft, below
 *     1 geared down. Above 1 the angle is ambiguous (the sensor turns more than once over the
 *     travel)
 * @param inverted whether the mechanism angle grows while the raw reading shrinks
 * @param wrap where the mechanism angle rolls over
 */
public record AbsoluteEncoderConfig(
    int channel,
    double offsetRotations,
    double sensorToMechanismRatio,
    boolean inverted,
    AngleWrap wrap) {}
