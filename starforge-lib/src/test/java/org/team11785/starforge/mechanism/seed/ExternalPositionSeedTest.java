package org.team11785.starforge.mechanism.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.StationaryMount;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoder;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderConfig;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIO;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIOInputs;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIOSim;
import org.team11785.starforge.sensor.encoder.SimEncoderSettings;
import org.team11785.starforge.sensor.encoder.WrapFromLowest;

/**
 * A pivot on its rotor sensor, seeded and checked by a duty-cycle encoder on the arm shaft. It
 * boots off its hard stop, so only the external encoder knows where it is.
 */
class ExternalPositionSeedTest {
  private static final double OFF_THE_STOP_RADIANS = Math.toRadians(30.0);
  private static final double ON_THE_STOP = 0.0;
  private static final double HORIZONTAL = 0.0;
  private static final double SKIPPED_RADIANS = Math.toRadians(25.0);
  private static final int LOOPS_BEFORE_SKIP = 10;
  private static final int SETTLE_LOOPS = 150;
  private static final double TOLERANCE_RADIANS = Math.toRadians(1.5);
  private static final double ENCODER_COUNTS_PER_REVOLUTION = 8192.0;
  private static final long SEED = 7L;
  private static final double ENCODER_NOISE_RADIANS = Math.toRadians(0.05);

  private static final double STILL_SPEED = 0.05;
  private static final int STILL_LOOPS = 10;
  private static final double RESEED_THRESHOLD = Math.toRadians(1.0);
  private static final double SKIP_THRESHOLD = Math.toRadians(10.0);
  private static final ExternalPositionSeedSettings SETTINGS =
      new ExternalPositionSeedSettings(STILL_SPEED, STILL_LOOPS, RESEED_THRESHOLD, SKIP_THRESHOLD);

  private static final int DIO_CHANNEL = 0;
  private static final double OFFSET_ROTATIONS = 0.4;
  private static final double ON_THE_SHAFT = 1.0;
  private static final double SEAM_RADIANS = Math.toRadians(-150.0);
  private static final AbsoluteEncoderConfig ENCODER =
      new AbsoluteEncoderConfig(
          DIO_CHANNEL, OFFSET_ROTATIONS, ON_THE_SHAFT, false, new WrapFromLowest(SEAM_RADIANS));

  private final PivotConfig config =
      ConfigVariants.pivotWithEncoder(PivotEncoder.externalAbsolute());
  private final PivotIOInputs inputs = new PivotIOInputs();
  private PivotIOSim io;
  private SeedTarget target;
  private final RecordingBeltSkipAlarm alarm = new RecordingBeltSkipAlarm();

  @Test
  void bootSeedFindsTheArmOffItsStop() {
    bootPivot(OFF_THE_STOP_RADIANS);
    AbsoluteEncoder encoder = encoderReading(simEncoder());
    ExternalPositionSeed seed = seedFrom(encoder);
    runLoops(encoder, seed, 1);
    runLoops(encoder, seed, 1);

    assertTrue(seed.seeded());
    assertEquals(io.truth().position(), inputs.positionRadians, TOLERANCE_RADIANS);
    assertEquals(
        config.startingAngleRadians() + OFF_THE_STOP_RADIANS,
        inputs.positionRadians,
        TOLERANCE_RADIANS);
  }

  @Test
  void skippedBeltWhileMovingRaisesTheAlertAndReseedsOnceStill() {
    bootPivot(OFF_THE_STOP_RADIANS);
    AbsoluteEncoder encoder = encoderReading(simEncoder());
    ExternalPositionSeed seed = seedFrom(encoder);
    runLoops(encoder, seed, 1);
    io.runToAngle(HORIZONTAL);
    runLoops(encoder, seed, LOOPS_BEFORE_SKIP);
    skipBelt();
    runLoops(encoder, seed, SETTLE_LOOPS);

    assertTrue(seed.skipDetected());
    assertEquals(1, alarm.raiseCount);
    assertTrue(Math.abs(alarm.lastDisagreement) > SKIP_THRESHOLD);
    assertTrue(seed.reseeds() >= 1);
    assertEquals(HORIZONTAL, io.truth().position(), TOLERANCE_RADIANS);
    assertEquals(io.truth().position(), inputs.positionRadians, TOLERANCE_RADIANS);
  }

  @Test
  void driftWhileStillIsReseededWithoutAnAlert() {
    bootPivot(ON_THE_STOP);
    AbsoluteEncoder encoder = encoderReading(simEncoder());
    ExternalPositionSeed seed = seedFrom(encoder);
    runLoops(encoder, seed, STILL_LOOPS);
    skipBelt();
    runLoops(encoder, seed, STILL_LOOPS + 1);

    assertFalse(seed.skipDetected());
    assertEquals(0, alarm.raiseCount);
    assertEquals(1, seed.reseeds());
  }

  @Test
  void disconnectedDutyCycleEncoderNeverReseeds() {
    bootPivot(ON_THE_STOP);
    AbsoluteEncoder encoder = encoderReading(new DeadDutyCycleIO(ENCODER));
    ExternalPositionSeed seed = seedFrom(encoder);
    runLoops(encoder, seed, STILL_LOOPS);
    double readingBeforeDrift = inputs.positionRadians;
    skipBelt();
    runLoops(encoder, seed, SETTLE_LOOPS);

    assertFalse(encoder.connected());
    assertFalse(seed.seeded());
    assertEquals(0, seed.reseeds());
    assertEquals(0, alarm.raiseCount);
    assertEquals(readingBeforeDrift + SKIPPED_RADIANS, inputs.positionRadians, TOLERANCE_RADIANS);
  }

  /** A pivot resting where it booted: on its lower hard stop, or held up off it by hand. */
  private void bootPivot(double offTheStopRadians) {
    io =
        new PivotIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(offTheStopRadians),
            new StationaryMount());
    target = new SimPivotSeedTarget(io, inputs);
  }

  private AbsoluteEncoderIOSim simEncoder() {
    return new AbsoluteEncoderIOSim(
        io.truth(),
        ENCODER,
        new SimEncoderSettings(ENCODER_NOISE_RADIANS, ENCODER_COUNTS_PER_REVOLUTION, 0.0, SEED));
  }

  private static AbsoluteEncoder encoderReading(AbsoluteEncoderIO encoderIO) {
    return new AbsoluteEncoder(encoderIO, new AbsoluteEncoderIOInputs(), new NoInputsLog());
  }

  private ExternalPositionSeed seedFrom(AbsoluteEncoder encoder) {
    return new ExternalPositionSeed(
        new AbsoluteEncoderPosition(encoder), SETTINGS, alarm, new NoSeedRecorder());
  }

  /** The belt jumps teeth: the rotor sensor moves on, the arm does not. */
  private void skipBelt() {
    io.resetAngle(inputs.positionRadians + SKIPPED_RADIANS);
  }

  private void runLoops(AbsoluteEncoder encoder, ExternalPositionSeed seed, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      encoder.refresh();
      io.updateInputs(inputs);
      seed.update(target);
    }
  }
}
