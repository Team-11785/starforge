package org.team11785.starforge.mechanism.roller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIO;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIOInputs;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIOSim;
import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;
import org.team11785.starforge.mechanism.roller.io.RollerIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.sensor.distance.FixedDistanceSource;
import org.team11785.starforge.sensor.distance.SimDistancePieceSight;
import org.team11785.starforge.simulation.gamepiece.PieceHolder;

/** The roller's sim piece sensor reads the game-piece simulation with no copying each loop. */
class PieceSensorSourceTest {
  private static final int CAPACITY = 1;
  private static final int EMPTY = 0;
  private static final double THRESHOLD_METERS = 0.1;
  private static final double PIECE_METERS = 0.04;
  private static final double WALL_METERS = 0.4;

  @Test
  void rollerSimSeesTheHolder() {
    PieceHolder holder = new PieceHolder(CAPACITY, EMPTY);
    RollerIOSim io =
        new RollerIOSim(
            MantaLikeConfigs.roller(), SimEnvironment.nominal(), SimPlantOptions.IDEAL, holder);
    RollerIOInputs inputs = new RollerIOInputs();

    io.updateInputs(inputs);
    assertFalse(inputs.pieceSensorTripped);
    holder.add();
    io.updateInputs(inputs);
    assertTrue(inputs.pieceSensorTripped);
  }

  @Test
  void simDistanceDrivesThePieceSensor() {
    FixedDistanceSource distance = new FixedDistanceSource(WALL_METERS);
    PieceSensorIOSim sensor =
        new PieceSensorIOSim(new SimDistancePieceSight(distance, THRESHOLD_METERS));
    PieceSensorIOInputs inputs = new PieceSensorIOInputs();

    sensor.updateInputs(inputs);
    assertFalse(inputs.tripped);
    distance.setDistanceMeters(PIECE_METERS);
    sensor.updateInputs(inputs);
    assertTrue(inputs.tripped);
  }

  @Test
  void olderTwoMethodSensorStillWorksThroughTheAdapter() {
    PieceSensorIO older = new OlderBeamBreak();
    PieceSensorIOInputs inputs = new PieceSensorIOInputs();

    older.updateInputs(inputs);
    assertTrue(inputs.tripped);
    assertTrue(inputs.connected);
  }
}
