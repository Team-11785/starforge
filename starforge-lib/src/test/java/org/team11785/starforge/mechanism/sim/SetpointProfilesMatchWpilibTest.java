package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.wpilib.math.trajectory.ExponentialProfile;
import org.wpilib.math.trajectory.ExponentialProfileSample;
import org.wpilib.math.trajectory.TrapezoidProfile;
import org.wpilib.math.trajectory.TrapezoidProfileSample;

/** The allocation-free profiles follow WPILib's generated ones, which allocate every sample. */
class SetpointProfilesMatchWpilibTest {
  private static final double DT = 0.001;
  private static final int STEPS = 3000;
  private static final double EPSILON = 1e-9;
  private static final double START = 0.1;
  private static final double GOAL = 1.4;
  private static final double CRUISE = 2.0;
  private static final double ACCELERATION = 4.0;
  private static final double KV = 4.4;
  private static final double KA = 0.2;
  private static final double MAX_VOLTS = 10.0;

  @Test
  void trapezoidMatchesUpAndDown() {
    compareTrapezoid(START, GOAL);
    compareTrapezoid(GOAL, START);
  }

  @Test
  void exponentialMatchesUpAndDown() {
    compareExponential(START, GOAL);
    compareExponential(GOAL, START);
  }

  private static void compareTrapezoid(double start, double goal) {
    TrapezoidSetpoints ours =
        new TrapezoidSetpoints(
            new MotionConstraints(CRUISE, ACCELERATION, 0.0, ProfileShape.TRAPEZOID));
    TrapezoidProfile wpilib =
        TrapezoidProfile.generate(
            new TrapezoidProfile.Constraints(CRUISE, ACCELERATION),
            new TrapezoidProfile.State(start, 0.0),
            new TrapezoidProfile.State(goal, 0.0));
    ours.reset(start, 0.0);
    for (int step = 0; step < STEPS; step++) {
      ours.advance(goal, DT);
      TrapezoidProfileSample state = wpilib.sampleAt((step + 1) * DT);
      assertEquals(state.position, ours.position(), EPSILON);
      assertEquals(state.velocity, ours.velocity(), EPSILON);
    }
  }

  private static void compareExponential(double start, double goal) {
    ExponentialSetpoints ours =
        new ExponentialSetpoints(
            new LiveGains(new MechanismGains(0.0, 0.0, 0.0, 0.0, KV, KA)), MAX_VOLTS);
    ExponentialProfile wpilib =
        ExponentialProfile.generate(
            ExponentialProfile.Constraints.fromCharacteristics(MAX_VOLTS, KV, KA),
            new ExponentialProfile.State(start, 0.0),
            new ExponentialProfile.State(goal, 0.0));
    ours.reset(start, 0.0);
    for (int step = 0; step < STEPS; step++) {
      ours.advance(goal, DT);
      ExponentialProfileSample state = wpilib.sampleAt((step + 1) * DT);
      assertEquals(state.position, ours.position(), EPSILON);
      assertEquals(state.velocity, ours.velocity(), EPSILON);
    }
  }
}
