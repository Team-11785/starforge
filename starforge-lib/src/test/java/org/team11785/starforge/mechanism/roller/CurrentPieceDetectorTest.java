package org.team11785.starforge.mechanism.roller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;

class CurrentPieceDetectorTest {
  private static final double THRESHOLD_AMPS = 30.0;
  private static final int LOOPS_REQUIRED = 3;
  private static final double FREE_SPINNING_AMPS = 5.0;
  private static final double STALLED_AMPS = 45.0;

  private final CurrentPieceDetector detector =
      new CurrentPieceDetector(THRESHOLD_AMPS, LOOPS_REQUIRED);
  private final RollerIOInputs inputs = new RollerIOInputs();

  @Test
  void sustainedCurrentMeansAPiece() {
    assertFalse(detect(STALLED_AMPS));
    assertFalse(detect(STALLED_AMPS));
    assertTrue(detect(STALLED_AMPS));
  }

  @Test
  void aStartupSpikeIsIgnored() {
    assertFalse(detect(STALLED_AMPS));
    assertFalse(detect(FREE_SPINNING_AMPS));
    assertFalse(detect(STALLED_AMPS));
    assertFalse(detect(STALLED_AMPS));
  }

  @Test
  void sensorDetectorReadsTheSensor() {
    SensorPieceDetector sensor = new SensorPieceDetector();
    assertFalse(sensor.detect(inputs));
    inputs.pieceSensorTripped = true;
    assertTrue(sensor.detect(inputs));
  }

  private boolean detect(double statorAmps) {
    inputs.statorCurrentAmps = statorAmps;
    return detector.detect(inputs);
  }
}
