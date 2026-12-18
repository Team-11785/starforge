package org.team11785.starforge.mechanism.roller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIONone;
import org.team11785.starforge.mechanism.roller.io.PieceSensorIOSim;
import org.team11785.starforge.mechanism.roller.io.RollerIOInputs;
import org.team11785.starforge.mechanism.roller.io.RollerIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;

class RollerIOSimTest {
  private static final double GOAL_RADIANS_PER_SECOND = 100.0;
  private static final double VELOCITY_TOLERANCE = 3.0;
  private static final double VOLTS = 6.0;
  private static final double MODEL_TOLERANCE = 0.02;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int RUN_LOOPS = LOOPS_PER_SECOND;
  private static final double DOUBLED = 2.0;

  private final RollerConfig config = MantaLikeConfigs.roller();
  private final RollerIOInputs inputs = new RollerIOInputs();
  private final RollerIOSim io = new RollerIOSim(config, SimEnvironment.nominal());

  @Test
  void velocityControlReachesTheGoal() {
    io.runVelocity(GOAL_RADIANS_PER_SECOND);
    run(RUN_LOOPS);

    assertEquals(GOAL_RADIANS_PER_SECOND, inputs.velocityRadiansPerSecond, VELOCITY_TOLERANCE);
  }

  @Test
  void steadyVoltageSpeedMatchesModelKv() {
    io.runVoltage(VOLTS);
    run(RUN_LOOPS);

    double expected = VOLTS / config.gains().kV();
    assertEquals(expected, inputs.velocityRadiansPerSecond, expected * MODEL_TOLERANCE);
  }

  @Test
  void pieceSensorPassesThroughToInputs() {
    run(1);
    assertFalse(inputs.pieceSensorTripped);

    io.setPieceSensorTripped(true);
    run(1);
    assertTrue(inputs.pieceSensorTripped);
  }

  @Test
  void sharedSimulatedSensorFeedsTheInputs() {
    PieceSensorIOSim sensor = new PieceSensorIOSim();
    RollerIOSim sensed =
        new RollerIOSim(config, SimEnvironment.nominal(), SimPlantOptions.IDEAL, sensor);
    sensor.setTripped(true);
    sensed.updateInputs(inputs);

    assertTrue(inputs.pieceSensorTripped);
    assertTrue(inputs.pieceSensorConnected);
  }

  @Test
  void noSensorIsNeverTripped() {
    PieceSensorIONone none = new PieceSensorIONone();
    assertFalse(none.tripped());
    assertTrue(none.connected());
  }

  @Test
  void newGainsReachTheSimulatedController() {
    MechanismGains gains = config.gains();
    io.useGains(
        new MechanismGains(
            gains.kP(), gains.kD(), gains.kS(), gains.kG(), gains.kV() * DOUBLED, gains.kA()));
    io.runVelocity(GOAL_RADIANS_PER_SECOND);
    run(RUN_LOOPS);

    assertTrue(inputs.velocityRadiansPerSecond > GOAL_RADIANS_PER_SECOND);
  }

  private void run(int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
