package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.model.ConstantGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.sim.TrapezoidSetpoints;

class RioProfiledSparkPositionControlTest {
  private static final double EPSILON = 1e-9;
  private static final double LOOP_SECONDS = 0.02;
  private static final double GOAL = 1.0;
  private static final double CRUISE = 2.0;
  private static final double ACCELERATION = 4.0;
  private static final MechanismGains GAINS = new MechanismGains(30.0, 0.0, 0.1, 0.5, 2.0, 0.2);

  private final RecordingSetpointSink sink = new RecordingSetpointSink();
  private final RioProfiledSparkPositionControl control =
      new RioProfiledSparkPositionControl(
          sink,
          new TrapezoidSetpoints(
              new MotionConstraints(CRUISE, ACCELERATION, 0.0, ProfileShape.TRAPEZOID)),
          new MechanismFeedforward(GAINS, new ConstantGravity()),
          LOOP_SECONDS);

  @Test
  void theFirstStepSendsThePositionOneLoopIntoTheProfile() {
    control.moveTo(GOAL, 0.0, 0.0, 0);

    double expectedPosition = 0.5 * ACCELERATION * LOOP_SECONDS * LOOP_SECONDS;
    assertEquals(SparkSetpointKind.POSITION, sink.lastKind);
    assertEquals(expectedPosition, sink.lastSetpoint, EPSILON);
  }

  @Test
  void theArbitraryFeedforwardIsTheModelAtTheProfileVelocityAndAcceleration() {
    control.moveTo(GOAL, 0.0, 0.0, 0);

    double velocity = ACCELERATION * LOOP_SECONDS;
    double expected = GAINS.kS() + GAINS.kG() + GAINS.kV() * velocity + GAINS.kA() * ACCELERATION;
    assertEquals(expected, sink.lastArbitraryFeedforwardVolts, EPSILON);
  }

  @Test
  void everyLoopAdvancesTheProfileUntilItReachesTheGoal() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    for (int loop = 0; loop < 100; loop++) {
      control.followLoop(sink.lastSetpoint, 0);
    }

    assertEquals(GOAL, sink.lastSetpoint, EPSILON);
    assertEquals(GAINS.kG(), sink.lastArbitraryFeedforwardVolts, EPSILON);
  }

  @Test
  void aHaltedProfileSendsNothing() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    control.halt();
    control.followLoop(0.0, 0);

    assertEquals(1, sink.sendCount);
  }

  @Test
  void aNewGoalContinuesFromTheProfileInsteadOfRestarting() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    control.followLoop(0.0, 0);
    double before = sink.lastSetpoint;
    control.moveTo(GOAL * 2.0, 0.0, 0.0, 0);

    assertTrue(sink.lastSetpoint > before);
  }
}
