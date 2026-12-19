package org.team11785.starforge.aiming.ballistic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.HubShooter;
import org.team11785.starforge.aiming.InterpolatedShotMap;
import org.team11785.starforge.aiming.ShotSolution;

class BallisticShotModelTest {
  private static final double GRAVITY = 9.80665;
  private static final double DISTANCE_METERS = 4.0;
  private static final double SPEED_TOLERANCE_METERS_PER_SEC = 0.01;
  private static final double TIME_TOLERANCE_SECONDS = 0.005;
  private static final double FLAT_RADIANS = Math.toRadians(25.0);
  private static final double HEIGHT_TOLERANCE_METERS = 0.002;

  @Test
  void matchesTheVacuumFormula() {
    ShotSolution shot = HubShooter.model(DragModel.NONE).solve(DISTANCE_METERS);
    double angle = shot.hoodRadians();
    double rise = HubShooter.TARGET_HEIGHT_METERS - HubShooter.EXIT_HEIGHT_METERS;
    double cos = Math.cos(angle);
    double exitSpeed =
        Math.sqrt(
            GRAVITY
                * DISTANCE_METERS
                * DISTANCE_METERS
                / (2.0 * cos * cos * (DISTANCE_METERS * Math.tan(angle) - rise)));

    assertEquals(
        exitSpeed,
        shot.flywheelRadiansPerSecond() * HubShooter.EXIT_SPEED_PER_FLYWHEEL_SPEED,
        SPEED_TOLERANCE_METERS_PER_SEC);
    assertEquals(
        DISTANCE_METERS / (exitSpeed * cos), shot.timeOfFlightSeconds(), TIME_TOLERANCE_SECONDS);
  }

  @Test
  void dragNeedsAFasterSlowerFlyingShot() {
    ShotSolution vacuum = HubShooter.model(DragModel.NONE).solve(DISTANCE_METERS);
    ShotSolution air = HubShooter.model(HubShooter.drag()).solve(DISTANCE_METERS);

    assertTrue(air.flywheelRadiansPerSecond() > vacuum.flywheelRadiansPerSecond());
    assertTrue(air.timeOfFlightSeconds() > vacuum.timeOfFlightSeconds());
  }

  @Test
  void theSolvedShotReachesTheTargetHeight() {
    BallisticShotModel model = HubShooter.model(HubShooter.drag());
    ShotSolution shot = model.solve(DISTANCE_METERS);

    FlightCrossing crossing =
        model.fly(
            DISTANCE_METERS,
            shot.flywheelRadiansPerSecond() * HubShooter.EXIT_SPEED_PER_FLYWHEEL_SPEED,
            shot.hoodRadians());

    assertEquals(HubShooter.TARGET_HEIGHT_METERS, crossing.heightMeters(), HEIGHT_TOLERANCE_METERS);
    assertTrue(crossing.verticalSpeedMetersPerSec() < 0.0);
  }

  @Test
  void generatesAMapThatSpinsFasterFartherAway() {
    InterpolatedShotMap map = HubShooter.map();

    assertEquals(19, map.rowCount());
    assertTrue(map.flywheelRadiansPerSecond(5.0) > map.flywheelRadiansPerSecond(2.0));
    assertTrue(map.timeOfFlightSeconds(5.0) > map.timeOfFlightSeconds(2.0));
  }

  @Test
  void refusesAHoodTooFlatToDropIn() {
    BallisticShotModel flat =
        new BallisticShotModel(
            HubShooter.geometry(),
            new FixedHoodAngle(FLAT_RADIANS),
            new ProjectileFlight(DragModel.NONE));

    assertThrows(IllegalArgumentException.class, new ShotSolving(flat, DISTANCE_METERS));
  }
}
