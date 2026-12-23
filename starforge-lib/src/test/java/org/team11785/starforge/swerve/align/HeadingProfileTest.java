package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.util.MathUtil;

class HeadingProfileTest {
  private static final double DT_SECONDS = 0.02;
  private static final double KP = 4.0;
  private static final double EPSILON = 1e-6;

  private final AlignConstraints limits = AlignConstraints.fast();
  private final HeadingProfile profile = new HeadingProfile(KP);

  @Test
  void followsTheProfileToTheGoalWhenTracking() {
    double heading = 0.0;
    profile.reset(heading, 0.0, limits);
    for (int i = 0; i < 150; i++) {
      heading += profile.step(DT_SECONDS, heading, Math.PI / 2, limits) * DT_SECONDS;
    }
    assertEquals(Math.PI / 2, heading, 1e-3);
  }

  @Test
  void crossesPiTheShortWay() {
    double heading = Math.toRadians(170.0);
    profile.reset(heading, 0.0, limits);
    double minUnwrapped = heading;
    for (int i = 0; i < 150; i++) {
      heading += profile.step(DT_SECONDS, heading, Math.toRadians(-170.0), limits) * DT_SECONDS;
      minUnwrapped = Math.min(minUnwrapped, heading);
    }
    assertEquals(Math.toRadians(190.0), heading, 1e-3);
    assertTrue(minUnwrapped >= Math.toRadians(170.0) - EPSILON);
  }

  @Test
  void keepsTheStartingTurnRate() {
    profile.reset(0.0, 1.0, limits);

    assertEquals(1.0, profile.setpoint().velocity, EPSILON);
  }

  @Test
  void aMovingGoalIsFollowedWithoutWrapJumps() {
    double heading = 0.0;
    profile.reset(heading, 0.0, limits);
    double goal = 0.0;
    for (int i = 0; i < 400; i++) {
      goal = MathUtil.angleModulus(goal + 0.01);
      heading += profile.step(DT_SECONDS, heading, goal, limits) * DT_SECONDS;
    }
    assertEquals(0.0, MathUtil.angleModulus(goal - heading), 0.05);
  }
}
