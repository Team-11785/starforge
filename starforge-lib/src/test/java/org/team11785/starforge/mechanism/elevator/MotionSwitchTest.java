package org.team11785.starforge.mechanism.elevator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;

/** Slow, fast and algae profiles switched while the robot runs. */
class MotionSwitchTest {
  private static final double GOAL_METERS = 1.5;
  private static final double SLOW_CRUISE = 0.5;
  private static final double SLOW_ACCELERATION = 1.0;
  private static final double NO_JERK = 0.0;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int ONE_SECOND = LOOPS_PER_SECOND;
  private static final int TWO_SECONDS = 2 * LOOPS_PER_SECOND;
  private static final int LONG_ENOUGH = 5 * LOOPS_PER_SECOND;
  private static final double CRUISE_SLACK = 1.02;

  private static final MotionConstraints SLOW =
      new MotionConstraints(SLOW_CRUISE, SLOW_ACCELERATION, NO_JERK, ProfileShape.TRAPEZOID);

  private final ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void slowProfileCapsTheSpeed() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.useMotion(SLOW);
    io.runToHeight(GOAL_METERS);
    for (int loop = 0; loop < ONE_SECOND; loop++) {
      io.updateInputs(inputs);
      assertTrue(inputs.velocityMetersPerSecond <= SLOW_CRUISE * CRUISE_SLACK);
    }
    assertTrue(inputs.positionMeters < GOAL_METERS - config.toleranceMeters());
  }

  @Test
  void switchingMidMoveKeepsGoingToTheGoal() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, LOOPS_PER_SECOND / 2);
    io.useMotion(SLOW);
    run(io, LONG_ENOUGH);

    assertEquals(GOAL_METERS, inputs.positionMeters, config.toleranceMeters());
  }

  @Test
  void switchingBackRestoresTheFastProfile() {
    ElevatorIOSim slow = new ElevatorIOSim(config, SimEnvironment.nominal());
    slow.useMotion(SLOW);
    slow.useMotion(config.motion());
    slow.runToHeight(GOAL_METERS);
    run(slow, TWO_SECONDS);

    assertEquals(GOAL_METERS, inputs.positionMeters, config.toleranceMeters());
  }

  private void run(ElevatorIOSim io, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
