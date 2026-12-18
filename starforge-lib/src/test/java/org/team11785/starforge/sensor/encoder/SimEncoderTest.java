package org.team11785.starforge.sensor.encoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.sensor.FixedTruth;

class SimEncoderTest {
  private static final int CHANNEL = 0;
  private static final double OFFSET_ROTATIONS = 0.6;
  private static final double ON_THE_SHAFT = 1.0;
  private static final double LOWEST_RADIANS = -Math.PI;
  private static final double ARM_ANGLE = Math.toRadians(20.0);
  private static final double COUNTS_PER_REVOLUTION = 1024.0;
  private static final double BOOT_OFFSET_RADIANS = Math.toRadians(2.0);
  private static final double NOISE_RADIANS = Math.toRadians(0.5);
  private static final long SEED = 11785L;
  private static final double EPSILON = 1e-9;
  private static final double ONE_COUNT_RADIANS = 2.0 * Math.PI / COUNTS_PER_REVOLUTION;
  private static final double QUADRATURE_CYCLES = 2048.0;
  private static final double METERS_PER_ROTATION = 0.1;
  private static final double MOVED_METERS = 0.123456;

  private final AbsoluteEncoderConfig config =
      new AbsoluteEncoderConfig(
          CHANNEL, OFFSET_ROTATIONS, ON_THE_SHAFT, true, new WrapFromLowest(LOWEST_RADIANS));

  @Test
  void idealAbsoluteEncoderReadsTheTruth() {
    AbsoluteEncoderIOInputs inputs = read(SimEncoderSettings.IDEAL);

    assertEquals(ARM_ANGLE, inputs.angleRadians, EPSILON);
  }

  @Test
  void quantizationAndBootOffsetShowUp() {
    AbsoluteEncoderIOInputs inputs =
        read(new SimEncoderSettings(0.0, COUNTS_PER_REVOLUTION, BOOT_OFFSET_RADIANS, SEED));

    assertEquals(ARM_ANGLE + BOOT_OFFSET_RADIANS, inputs.angleRadians, ONE_COUNT_RADIANS);
    double counts = inputs.rawRotations * COUNTS_PER_REVOLUTION;
    assertEquals(Math.rint(counts), counts, EPSILON);
  }

  @Test
  void sameSeedGivesTheSameNoise() {
    SimEncoderSettings noisy = new SimEncoderSettings(NOISE_RADIANS, 0.0, 0.0, SEED);

    assertEquals(read(noisy).angleRadians, read(noisy).angleRadians, EPSILON);
    assertNotEquals(ARM_ANGLE, read(noisy).angleRadians);
  }

  @Test
  void cutWireReportsDisconnected() {
    AbsoluteEncoderIOSim io =
        new AbsoluteEncoderIOSim(new FixedTruth(ARM_ANGLE), config, SimEncoderSettings.IDEAL);
    io.setConnected(false);
    AbsoluteEncoderIOInputs inputs = new AbsoluteEncoderIOInputs();
    io.updateInputs(inputs);

    assertFalse(inputs.connected);
  }

  @Test
  void quadratureCountsHowFarTheMechanismMoved() {
    QuadratureEncoderConfig quadrature =
        new QuadratureEncoderConfig(0, 1, QUADRATURE_CYCLES, METERS_PER_ROTATION, false);
    FixedTruth truth = new FixedTruth(1.0);
    RelativeEncoderIOSim io = new RelativeEncoderIOSim(truth, quadrature, SimEncoderSettings.IDEAL);
    truth.moveTo(1.0 + MOVED_METERS, 0.0);
    RelativeEncoderIOInputs inputs = new RelativeEncoderIOInputs();
    io.updateInputs(inputs);

    double metersPerCount = METERS_PER_ROTATION / (4.0 * QUADRATURE_CYCLES);
    assertEquals(MOVED_METERS, inputs.position, metersPerCount);
    assertEquals(METERS_PER_ROTATION / QUADRATURE_CYCLES, quadrature.distancePerPulse(), EPSILON);
  }

  private AbsoluteEncoderIOInputs read(SimEncoderSettings settings) {
    AbsoluteEncoderIOSim io = new AbsoluteEncoderIOSim(new FixedTruth(ARM_ANGLE), config, settings);
    AbsoluteEncoderIOInputs inputs = new AbsoluteEncoderIOInputs();
    io.updateInputs(inputs);
    return inputs;
  }
}
