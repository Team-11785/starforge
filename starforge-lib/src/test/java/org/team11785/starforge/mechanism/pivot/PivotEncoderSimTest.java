package org.team11785.starforge.mechanism.pivot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.StationaryMount;

/** A pivot that boots off its hard stop: only an absolute encoder knows where it is. */
class PivotEncoderSimTest {
  private static final double OFF_THE_STOP_RADIANS = Math.toRadians(30.0);

  /** One loop of the arm sagging under gravity before the first reading. */
  private static final double EPSILON = Math.toRadians(1.0);

  private static final int CANCODER_ID = 30;
  private static final double NO_MAGNET_OFFSET = 0.0;
  private static final boolean COUNTER_CLOCKWISE = false;

  private final SimPlantOptions bootedOffTheStop =
      SimPlantOptions.IDEAL.withBootPositionOffset(OFF_THE_STOP_RADIANS);

  @Test
  void rotorSensorReadsTheConfiguredStartWhereverTheArmIs() {
    PivotConfig config = ConfigVariants.pivotWithEncoder(PivotEncoder.rotor());

    assertEquals(config.startingAngleRadians(), bootReading(config), EPSILON);
  }

  @Test
  void fusedCANcoderReadsTheTrueAngle() {
    PivotConfig config =
        ConfigVariants.pivotWithEncoder(
            PivotEncoder.fusedCANcoder(CANCODER_ID, NO_MAGNET_OFFSET, COUNTER_CLOCKWISE));

    assertEquals(
        config.startingAngleRadians() + OFF_THE_STOP_RADIANS, bootReading(config), EPSILON);
  }

  @Test
  void remoteCANcoderReadsTheTrueAngle() {
    PivotConfig config =
        ConfigVariants.pivotWithEncoder(
            PivotEncoder.remoteCANcoder(CANCODER_ID, NO_MAGNET_OFFSET, COUNTER_CLOCKWISE));

    assertEquals(
        config.startingAngleRadians() + OFF_THE_STOP_RADIANS, bootReading(config), EPSILON);
  }

  private double bootReading(PivotConfig config) {
    PivotIOSim io =
        new PivotIOSim(config, SimEnvironment.nominal(), bootedOffTheStop, new StationaryMount());
    PivotIOInputs inputs = new PivotIOInputs();
    io.updateInputs(inputs);
    return inputs.positionRadians;
  }
}
