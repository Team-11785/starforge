package org.team11785.starforge.mechanism.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TurretAimPlannerTest {
  private static final double EPSILON = 1e-9;
  private static final double ROBOT_SPIN = 1.5;
  private static final double SHOT_RATE = 0.4;

  private final TurretAimPlanner planner = new TurretAimPlanner(TurretTestConfigs.turret());

  @Test
  void aSmallFieldAimTracksWithTheSpinFedForward() {
    planner.planFieldAim(Math.toRadians(40.0), SHOT_RATE, Math.toRadians(30.0), ROBOT_SPIN, 0.1);

    assertTrue(planner.tracking());
    assertEquals(Math.toRadians(10.0), planner.goalRadians(), EPSILON);
    assertEquals(SHOT_RATE - ROBOT_SPIN, planner.goalRateRadPerSec(), EPSILON);
  }

  @Test
  void aFarFieldAimUsesTheProfile() {
    planner.planFieldAim(Math.toRadians(120.0), SHOT_RATE, 0.0, ROBOT_SPIN, 0.0);

    assertFalse(planner.tracking());
  }

  @Test
  void anUnwindNearTheLimitIsAProfiledMove() {
    double nearTheLimit = TurretTestConfigs.WRAP_RADIANS - Math.toRadians(5.0);

    planner.planFieldAim(Math.toRadians(-80.0), 0.0, 0.0, 0.0, nearTheLimit);

    assertEquals(Math.toRadians(-80.0), planner.goalRadians(), EPSILON);
    assertFalse(planner.tracking());
  }

  @Test
  void aMoveHasNoFeedforward() {
    planner.planMove(Math.toRadians(45.0), 0.0);

    assertEquals(0.0, planner.goalRateRadPerSec(), EPSILON);
    assertFalse(planner.tracking());
  }
}
