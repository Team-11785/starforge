package org.team11785.starforge.sensor.distance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.sensor.FixedTruth;

class DistanceSensorTest {
  private static final DistanceRange RANGE = new DistanceRange(0.3, 5.0);
  private static final double TARGET_METERS = 1.0;
  private static final double NOISE_METERS = 0.01;
  private static final double DROPOUT = 0.2;
  private static final long SEED = 42L;
  private static final int SAMPLES = 5000;
  private static final double DROPOUT_TOLERANCE = 0.03;
  private static final double EPSILON = 1e-9;
  private static final double MAXBOTIX_METERS_PER_VOLT = 2.6;
  private static final int STALE_LOOPS = 3;

  @Test
  void sameSeedGivesTheSameReadings() {
    SimDistanceSettings settings = new SimDistanceSettings(NOISE_METERS, DROPOUT, RANGE, SEED);
    DistanceSensorIOSim first =
        new DistanceSensorIOSim(new FixedDistanceSource(TARGET_METERS), settings);
    DistanceSensorIOSim second =
        new DistanceSensorIOSim(new FixedDistanceSource(TARGET_METERS), settings);
    DistanceSensorIOInputs firstInputs = new DistanceSensorIOInputs();
    DistanceSensorIOInputs secondInputs = new DistanceSensorIOInputs();
    for (int sample = 0; sample < SAMPLES; sample++) {
      first.updateInputs(firstInputs);
      second.updateInputs(secondInputs);
      assertEquals(firstInputs.distanceMeters, secondInputs.distanceMeters, EPSILON);
      assertEquals(firstInputs.valid, secondInputs.valid);
    }
  }

  @Test
  void dropoutRateMatchesTheSetting() {
    DistanceSensorIOSim io =
        new DistanceSensorIOSim(
            new FixedDistanceSource(TARGET_METERS),
            new SimDistanceSettings(NOISE_METERS, DROPOUT, RANGE, SEED));
    DistanceSensorIOInputs inputs = new DistanceSensorIOInputs();
    int invalid = 0;
    for (int sample = 0; sample < SAMPLES; sample++) {
      io.updateInputs(inputs);
      invalid += inputs.valid ? 0 : 1;
    }

    assertEquals(DROPOUT, (double) invalid / SAMPLES, DROPOUT_TOLERANCE);
  }

  @Test
  void outOfRangeIsReportedButInvalid() {
    DistanceSensorIOInputs inputs = readIdeal(new FixedDistanceSource(RANGE.minimumMeters() / 2.0));

    assertTrue(inputs.connected);
    assertFalse(inputs.valid);
  }

  @Test
  void distanceFollowsTheMechanism() {
    FixedTruth carriage = new FixedTruth(0.5);
    DistanceSensorIOInputs inputs = readIdeal(new PositionDistanceSource(carriage, 0.4, 1.0));

    assertEquals(0.9, inputs.distanceMeters, EPSILON);
    assertTrue(inputs.valid);
  }

  @Test
  void unpluggedSimIsInvalidAndDisconnected() {
    DistanceSensorIOSim io =
        new DistanceSensorIOSim(
            new FixedDistanceSource(TARGET_METERS), SimDistanceSettings.ideal(RANGE));
    io.setConnected(false);
    DistanceSensorIOInputs inputs = new DistanceSensorIOInputs();
    io.updateInputs(inputs);

    assertFalse(inputs.connected);
    assertFalse(inputs.valid);
  }

  @Test
  void analogUltrasonicScalesVoltsAndSeesAnUnpluggedInput() {
    AnalogUltrasonicReading reading =
        new AnalogUltrasonicReading(
            new AnalogUltrasonicConfig(0, MAXBOTIX_METERS_PER_VOLT, 0.0, RANGE));
    DistanceSensorIOInputs inputs = new DistanceSensorIOInputs();

    reading.fill(inputs, 0.5);
    assertEquals(1.3, inputs.distanceMeters, EPSILON);
    assertTrue(inputs.valid);
    reading.fill(inputs, 0.0);
    assertFalse(inputs.connected);
    assertFalse(inputs.valid);
  }

  @Test
  void pingSensorGoesStaleWithoutEchoes() {
    FreshnessTracker freshness = new FreshnessTracker(STALE_LOOPS);

    assertFalse(freshness.update(false));
    assertTrue(freshness.update(true));
    assertTrue(freshness.update(false));
    assertTrue(freshness.update(false));
    assertFalse(freshness.update(false));
  }

  private static DistanceSensorIOInputs readIdeal(SimDistanceSource source) {
    DistanceSensorIOSim io = new DistanceSensorIOSim(source, SimDistanceSettings.ideal(RANGE));
    DistanceSensorIOInputs inputs = new DistanceSensorIOInputs();
    io.updateInputs(inputs);
    return inputs;
  }
}
