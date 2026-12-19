package org.team11785.starforge.aiming.ready;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.HubShooter;
import org.team11785.starforge.aiming.InterpolatedShotMap;

class ReadyToShootGateTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double DEBOUNCE_SECONDS = 0.1;
  private static final int LOOPS_BEFORE_OPEN = 4;
  private static final ReadyGateSettings SETTINGS =
      new ReadyGateSettings(
          10.0, Math.toRadians(1.0), 0.5, Math.toRadians(0.5), 3.0, 4.0, DEBOUNCE_SECONDS);

  private final InterpolatedShotMap map = HubShooter.map();
  private final AimOnTarget aim = StandardReadyChecks.aimCheck(SETTINGS, HubShooter.target());
  private final ReadyToShootGate gate =
      new ReadyToShootGate(StandardReadyChecks.create(SETTINGS, map, aim), DEBOUNCE_SECONDS);
  private final ShotConditions conditions = goodShot();

  @Test
  void opensOnlyAfterTheDebounce() {
    for (int loop = 0; loop < LOOPS_BEFORE_OPEN; loop++) {
      assertFalse(gate.update(conditions, LOOP_SECONDS));
      assertEquals(ShotBlocker.SETTLING, gate.blockedBy());
    }

    assertTrue(gate.update(conditions, LOOP_SECONDS));
    assertEquals(ShotBlocker.NONE, gate.blockedBy());
  }

  @Test
  void aSlowFlywheelBlocksAndRestartsTheDebounce() {
    openGate();
    conditions.flywheelRadiansPerSecond -= 20.0;

    assertFalse(gate.update(conditions, LOOP_SECONDS));
    assertEquals(ShotBlocker.FLYWHEEL, gate.blockedBy());
    conditions.flywheelRadiansPerSecond += 20.0;
    assertFalse(gate.update(conditions, LOOP_SECONDS));
  }

  @Test
  void reportsTheFirstFailingCheck() {
    conditions.robotSpeedMetersPerSec = 4.0;
    conditions.hoodRadians += 0.5;

    gate.update(conditions, LOOP_SECONDS);

    assertEquals(ShotBlocker.ROBOT_SPEED, gate.blockedBy());
  }

  @Test
  void blocksOutsideTheShotMap() {
    conditions.distanceMeters = HubShooter.FARTHEST_METERS + 1.0;

    gate.update(conditions, LOOP_SECONDS);

    assertEquals(ShotBlocker.OUT_OF_RANGE, gate.blockedBy());
  }

  @Test
  void theAimToleranceIsTheTargetsAngularSize() {
    double near = aim.toleranceRadians(2.0);
    double far = aim.toleranceRadians(5.0);

    assertEquals(Math.atan2(0.25, 2.0), near, 1e-12);
    assertTrue(far < near);
    assertEquals(Math.toRadians(0.5), aim.toleranceRadians(100.0), 1e-12);
  }

  @Test
  void anAimJustOutsideTheToleranceBlocks() {
    conditions.aimRadians = conditions.aimGoalRadians + aim.toleranceRadians(3.0) * 1.01;

    gate.update(conditions, LOOP_SECONDS);

    assertEquals(ShotBlocker.AIM, gate.blockedBy());
  }

  @Test
  void hardAccelerationBlocks() {
    conditions.robotAccelerationMetersPerSecSquared = 6.0;

    gate.update(conditions, LOOP_SECONDS);

    assertEquals(ShotBlocker.ROBOT_ACCELERATION, gate.blockedBy());
  }

  private void openGate() {
    for (int loop = 0; loop <= LOOPS_BEFORE_OPEN; loop++) {
      gate.update(conditions, LOOP_SECONDS);
    }
    assertTrue(gate.ready());
  }

  private static ShotConditions goodShot() {
    ShotConditions shot = new ShotConditions();
    shot.distanceMeters = 3.0;
    shot.flywheelGoalRadiansPerSecond = 350.0;
    shot.flywheelRadiansPerSecond = 352.0;
    shot.hoodGoalRadians = 1.0;
    shot.hoodRadians = 1.005;
    shot.aimGoalRadians = 0.3;
    shot.aimRadians = 0.3 + Math.toRadians(1.0);
    shot.robotSpeedMetersPerSec = 1.0;
    shot.robotAccelerationMetersPerSecSquared = 1.0;
    return shot;
  }
}
