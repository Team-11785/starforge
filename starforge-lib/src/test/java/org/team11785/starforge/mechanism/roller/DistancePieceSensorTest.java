package org.team11785.starforge.mechanism.roller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.roller.io.DistancePieceSensor;
import org.team11785.starforge.mechanism.roller.io.DistancePieceSettings;
import org.team11785.starforge.mechanism.roller.io.PieceFromDistance;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIOInputs;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.sensor.distance.DistanceRange;
import org.team11785.starforge.sensor.distance.DistanceSensor;
import org.team11785.starforge.sensor.distance.DistanceSensorIOInputs;
import org.team11785.starforge.sensor.distance.DistanceSensorIOSim;
import org.team11785.starforge.sensor.distance.HeldPieceDistanceSource;
import org.team11785.starforge.sensor.distance.SimDistanceSettings;
import org.team11785.starforge.simulation.gamepiece.PieceHolder;

class DistancePieceSensorTest {
  private static final double THRESHOLD_METERS = 0.10;
  private static final double HYSTERESIS_METERS = 0.02;
  private static final int DEBOUNCE_LOOPS = 3;
  private static final DistancePieceSettings SETTINGS =
      new DistancePieceSettings(THRESHOLD_METERS, HYSTERESIS_METERS, DEBOUNCE_LOOPS);
  private static final double CLOSE = 0.05;
  private static final double INSIDE_HYSTERESIS = 0.11;
  private static final double FAR = 0.30;
  private static final boolean VALID = true;
  private static final boolean INVALID = false;
  private static final DistanceRange RANGE = new DistanceRange(0.0, 1.0);
  private static final double NOISE_METERS = 0.005;
  private static final double NO_DROPOUTS = 0.0;
  private static final long SEED = 3L;
  private static final int CAPACITY = 1;
  private static final int EMPTY = 0;

  private final PieceSensorIOInputs lastInputs = new PieceSensorIOInputs();

  @Test
  void pieceIsReportedOnlyAfterTheDebounce() {
    PieceFromDistance detector = new PieceFromDistance(SETTINGS);

    for (int loop = 1; loop < DEBOUNCE_LOOPS; loop++) {
      assertFalse(detector.update(CLOSE, VALID));
    }
    assertTrue(detector.update(CLOSE, VALID));
  }

  @Test
  void oneNoisyLoopDoesNotFlipTheState() {
    PieceFromDistance detector = seenPiece();

    assertTrue(detector.update(FAR, VALID));
    assertTrue(detector.update(CLOSE, VALID));
    for (int loop = 0; loop < 2 * DEBOUNCE_LOOPS; loop++) {
      assertTrue(detector.update(CLOSE, VALID));
    }
  }

  @Test
  void hysteresisHoldsThePieceJustPastTheThreshold() {
    PieceFromDistance detector = seenPiece();

    for (int loop = 0; loop < 2 * DEBOUNCE_LOOPS; loop++) {
      assertTrue(detector.update(INSIDE_HYSTERESIS, VALID));
    }
    for (int loop = 0; loop < DEBOUNCE_LOOPS; loop++) {
      detector.update(FAR, VALID);
    }
    assertFalse(detector.pieceSeen());
    for (int loop = 0; loop < 2 * DEBOUNCE_LOOPS; loop++) {
      assertFalse(detector.update(INSIDE_HYSTERESIS, VALID));
    }
  }

  @Test
  void invalidReadingsCountAsNoPiece() {
    PieceFromDistance detector = seenPiece();
    for (int loop = 0; loop < DEBOUNCE_LOOPS; loop++) {
      detector.update(CLOSE, INVALID);
    }

    assertFalse(detector.pieceSeen());
  }

  @Test
  void simulatedHolderDrivesTheRollerPieceSensor() {
    PieceHolder holder = new PieceHolder(CAPACITY, EMPTY);
    DistanceSensor distance =
        new DistanceSensor(
            new DistanceSensorIOSim(
                new HeldPieceDistanceSource(holder, CLOSE, FAR),
                new SimDistanceSettings(NOISE_METERS, NO_DROPOUTS, RANGE, SEED)),
            new DistanceSensorIOInputs(),
            new NoInputsLog());
    DistancePieceSensor pieceSensor = new DistancePieceSensor(distance, SETTINGS);

    assertFalse(runLoops(distance, pieceSensor, DEBOUNCE_LOOPS));
    holder.add();
    assertTrue(runLoops(distance, pieceSensor, DEBOUNCE_LOOPS));
    holder.remove();
    assertFalse(runLoops(distance, pieceSensor, DEBOUNCE_LOOPS));
    assertTrue(lastInputs.connected);
  }

  private static PieceFromDistance seenPiece() {
    PieceFromDistance detector = new PieceFromDistance(SETTINGS);
    for (int loop = 0; loop < DEBOUNCE_LOOPS; loop++) {
      detector.update(CLOSE, VALID);
    }
    return detector;
  }

  private boolean runLoops(DistanceSensor distance, DistancePieceSensor pieceSensor, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      distance.refresh();
      pieceSensor.updateInputs(lastInputs);
    }
    return lastInputs.tripped;
  }
}
