/**
 * Encoders that are not a motor's own: absolute ({@link AbsoluteEncoderIO}: duty-cycle on a DIO,
 * analog, potentiometer, CANcoder, sim, none) and relative ({@link RelativeEncoderIO}: quadrature
 * on two DIOs, sim, none). Each reports in mechanism units after its offset, ratio and inversion.
 * The conversion and health logic live in plain classes so tests never touch the HAL.
 */
package org.team11785.starforge.sensor.encoder;
