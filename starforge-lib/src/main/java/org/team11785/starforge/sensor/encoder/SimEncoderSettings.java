package org.team11785.starforge.sensor.encoder;

/**
 * How realistic a simulated encoder is. Deterministic for a given seed.
 *
 * @param noise standard deviation of the Gaussian noise, in mechanism units
 * @param countsPerRevolution sensor counts per sensor rotation (1024 for an MA3 in 10-bit, 8192 for
 *     a Through Bore duty cycle); 0 for no quantization
 * @param bootOffset added to the truth: a calibration error for an absolute encoder, the reading at
 *     boot for a relative one, in mechanism units
 * @param seed the random seed
 */
public record SimEncoderSettings(
    double noise, double countsPerRevolution, double bootOffset, long seed) {
  private static final double NO_NOISE = 0.0;
  private static final double UNQUANTIZED = 0.0;
  private static final double NO_OFFSET = 0.0;
  private static final long ANY_SEED = 0L;

  public static final SimEncoderSettings IDEAL =
      new SimEncoderSettings(NO_NOISE, UNQUANTIZED, NO_OFFSET, ANY_SEED);
}
