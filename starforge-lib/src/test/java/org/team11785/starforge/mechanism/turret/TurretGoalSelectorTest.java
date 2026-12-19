package org.team11785.starforge.mechanism.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.SoftLimits;

class TurretGoalSelectorTest {
  private static final double EPSILON = 1e-9;
  private static final double WRAP = Math.toRadians(270.0);
  private static final double HALF_WRAP = Math.toRadians(150.0);

  private final TurretGoalSelector wide = new TurretGoalSelector(new SoftLimits(-WRAP, WRAP));
  private final TurretGoalSelector narrow =
      new TurretGoalSelector(new SoftLimits(-HALF_WRAP, HALF_WRAP));

  @Test
  void turnsTheShortWayAcrossPlusMinusPi() {
    double goal = wide.select(Math.toRadians(-170.0), Math.toRadians(170.0));

    assertEquals(Math.toRadians(190.0), goal, EPSILON);
    assertTrue(wide.lastGoalReachable());
  }

  @Test
  void unwindsTheLongWayInsteadOfCrossingTheLimit() {
    double goal = wide.select(Math.toRadians(-60.0), Math.toRadians(260.0));

    assertEquals(Math.toRadians(-60.0), goal, EPSILON);
  }

  @Test
  void acceptsAGoalGivenOnAnyTurn() {
    double goal = wide.select(Math.toRadians(30.0) + 4.0 * Math.PI, 0.0);

    assertEquals(Math.toRadians(30.0), goal, EPSILON);
  }

  @Test
  void aDeadZoneGoalGoesToTheNearerEnd() {
    double goal = narrow.select(Math.toRadians(170.0), 0.0);

    assertEquals(HALF_WRAP, goal, EPSILON);
    assertFalse(narrow.lastGoalReachable());
  }

  @Test
  void aDeadZoneGoalOnTheOtherSideGoesToTheMinimum() {
    double goal = narrow.select(Math.toRadians(-175.0), 0.0);

    assertEquals(-HALF_WRAP, goal, EPSILON);
  }
}
