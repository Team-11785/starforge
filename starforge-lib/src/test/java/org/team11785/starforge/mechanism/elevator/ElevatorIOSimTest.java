package org.team11785.starforge.mechanism.elevator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;

class ElevatorIOSimTest {
  private static final double GOAL_METERS = 1.2;
  private static final double TOLERANCE_METERS = 0.01;
  private static final double STILL_METERS_PER_SECOND = 0.02;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int MOVE_LOOPS = 2 * LOOPS_PER_SECOND;
  private static final int SHORT_LOOPS = LOOPS_PER_SECOND / 2;
  private static final int LONG_LOOPS = 3 * LOOPS_PER_SECOND;
  private static final double FULL_VOLTS = 12.0;
  private static final double MAX_OVERRUN_METERS = 0.05;
  private static final double CRUISE_SLACK = 1.02;
  private static final double MAX_STATOR_AMPS = 80.0;
  private static final double CURRENT_SLACK = 1.01;

  private final ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void motionMagicReachesAndHoldsTheGoal() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, MOVE_LOOPS);

    assertEquals(GOAL_METERS, inputs.positionMeters, TOLERANCE_METERS);
    assertEquals(0.0, inputs.velocityMetersPerSecond, STILL_METERS_PER_SECOND);
  }

  @Test
  void motionMagicIsNotDoneHalfWayThroughTheProfile() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, SHORT_LOOPS);

    assertTrue(inputs.positionMeters < GOAL_METERS - TOLERANCE_METERS);
    assertTrue(inputs.velocityMetersPerSecond <= config.motion().cruiseVelocity() * CRUISE_SLACK);
  }

  @Test
  void exponentialProfileReachesTheGoal() {
    ElevatorIOSim io =
        new ElevatorIOSim(
            MantaLikeConfigs.elevator(ProfileShape.EXPONENTIAL), SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, MOVE_LOOPS);

    assertEquals(GOAL_METERS, inputs.positionMeters, TOLERANCE_METERS);
  }

  @Test
  void softLimitStopsFullVoltageAtTheTop() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runVoltage(FULL_VOLTS);
    run(io, LONG_LOOPS);

    assertTrue(inputs.positionMeters <= config.travel().maximum() + MAX_OVERRUN_METERS);
  }

  @Test
  void statorCurrentStaysWithinTheLimit() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runVoltage(FULL_VOLTS);
    for (int loop = 0; loop < SHORT_LOOPS; loop++) {
      io.updateInputs(inputs);
      assertTrue(inputs.statorCurrentAmps <= MAX_STATOR_AMPS * CURRENT_SLACK);
    }
  }

  @Test
  void gravityPullsAnIdleElevatorDown() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, MOVE_LOOPS);
    io.stop();
    run(io, LONG_LOOPS);

    assertTrue(inputs.positionMeters < GOAL_METERS - TOLERANCE_METERS);
  }

  private void run(ElevatorIOSim io, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
