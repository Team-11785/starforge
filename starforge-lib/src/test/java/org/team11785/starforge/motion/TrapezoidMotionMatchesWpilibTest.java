package org.team11785.starforge.motion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.trajectory.TrapezoidProfileSample;

/** One allocation-free step lands where WPILib's generated profile does, for any reachable move. */
class TrapezoidMotionMatchesWpilibTest {
  private static final long SEED = 11785L;
  private static final int MOVES = 5000;
  private static final double MAX_VELOCITY = 3.0;
  private static final double MAX_ACCELERATION = 5.0;
  private static final double POSITION_RANGE = 4.0;
  private static final double LONGEST_STEP_SECONDS = 1.5;
  private static final double EPSILON = 1e-6;

  private final Random random = new Random(SEED);
  private final TrapezoidMotion motion = new TrapezoidMotion(MAX_VELOCITY, MAX_ACCELERATION);

  @Test
  void movesThatEndAtRestMatch() {
    for (int move = 0; move < MOVES; move++) {
      compareRandomMove(0.0);
    }
  }

  @Test
  void movesThatEndMovingMatch() {
    for (int move = 0; move < MOVES; move++) {
      compareRandomMove(within(MAX_VELOCITY));
    }
  }

  private void compareRandomMove(double goalVelocity) {
    double start = within(POSITION_RANGE);
    double startVelocity = within(MAX_VELOCITY);
    double goal = within(POSITION_RANGE);
    TrapezoidProfile wpilib =
        TrapezoidProfile.generate(
            new TrapezoidProfile.Constraints(MAX_VELOCITY, MAX_ACCELERATION),
            new TrapezoidProfile.State(start, startVelocity),
            new TrapezoidProfile.State(goal, goalVelocity));
    double seconds = Math.min(random.nextDouble() * LONGEST_STEP_SECONDS, wpilib.duration());
    ProfileState ours = new ProfileState(start, startVelocity);

    motion.step(ours, goal, goalVelocity, seconds);

    TrapezoidProfileSample expected = wpilib.sampleAt(seconds);
    String move =
        String.format(
            "from %f at %f to %f at %f after %f s",
            start, startVelocity, goal, goalVelocity, seconds);
    assertEquals(expected.position, ours.position, EPSILON, move);
    assertEquals(expected.velocity, ours.velocity, EPSILON, move);
  }

  private double within(double range) {
    return (random.nextDouble() * 2.0 - 1.0) * range;
  }
}
