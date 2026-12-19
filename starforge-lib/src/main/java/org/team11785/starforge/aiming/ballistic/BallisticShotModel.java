package org.team11785.starforge.aiming.ballistic;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.aiming.InterpolatedShotMap;
import org.team11785.starforge.aiming.ShotSolution;

/**
 * Solves shots from physics. At a fixed launch angle the height a piece has when it reaches the
 * target's distance only grows with exit speed, with or without drag, so the speed that puts it at
 * the target's height is found by bisection. Use it to generate a first shot map before any shot is
 * logged, then correct the map with {@code starforge shotmap}. Not for the robot loop: each solve
 * flies the piece about sixty times.
 */
public class BallisticShotModel {
  private static final double SLOWEST_EXIT_METERS_PER_SEC = 0.1;
  private static final double FASTEST_EXIT_METERS_PER_SEC = 50.0;
  private static final int BISECTION_STEPS = 60;
  private static final double LONGEST_FLIGHT_SECONDS = 10.0;
  private static final double CARPET_METERS = 0.0;
  private static final double AT_THE_LAUNCHER = 0.0;
  private static final double NO_SIDEWAYS_SPEED = 0.0;
  private static final double LEVEL = 0.0;
  private static final double HALF = 0.5;
  private static final double ROW_ROUNDING_METERS = 1e-9;

  private final LaunchGeometry geometry;
  private final HoodSchedule hood;
  private final ProjectileFlight flight;
  private final FlyingProjectile piece = new FlyingProjectile();
  private final FlightCrossing crossing = new FlightCrossing();

  public BallisticShotModel(LaunchGeometry geometry, HoodSchedule hood, ProjectileFlight flight) {
    this.geometry = geometry;
    this.hood = hood;
    this.flight = flight;
  }

  /**
   * The still-robot shot at a horizontal distance.
   *
   * @throws IllegalArgumentException when no exit speed reaches the target, or the piece would
   *     still be rising there (the hood is too flat to drop it in)
   */
  public ShotSolution solve(double distanceMeters) {
    double launchAngle = hood.launchAngleRadians(distanceMeters);
    double exitSpeed = exitSpeedFor(distanceMeters, launchAngle);
    fly(distanceMeters, exitSpeed, launchAngle);
    requireDescending(distanceMeters);
    return new ShotSolution(
        distanceMeters,
        exitSpeed / geometry.exitSpeedPerFlywheelSpeed(),
        launchAngle,
        crossing.timeSeconds());
  }

  /** A table from {@code nearestMeters} to {@code farthestMeters}, one row per step. */
  public InterpolatedShotMap generateMap(
      double nearestMeters, double farthestMeters, double stepMeters) {
    List<ShotSolution> rows = new ArrayList<>();
    for (double distance = nearestMeters;
        distance <= farthestMeters + ROW_ROUNDING_METERS;
        distance += stepMeters) {
      rows.add(solve(distance));
    }
    return new InterpolatedShotMap(rows);
  }

  /** Flies a shot and reports where it crossed a distance, for checks and the sim test. */
  public FlightCrossing fly(double distanceMeters, double exitSpeed, double launchAngleRadians) {
    piece.launch(
        AT_THE_LAUNCHER,
        AT_THE_LAUNCHER,
        geometry.exitHeightMeters(),
        exitSpeed * Math.cos(launchAngleRadians),
        NO_SIDEWAYS_SPEED,
        exitSpeed * Math.sin(launchAngleRadians));
    flyUntilCrossing(distanceMeters);
    return crossing;
  }

  private double exitSpeedFor(double distanceMeters, double launchAngle) {
    double slow = SLOWEST_EXIT_METERS_PER_SEC;
    double fast = FASTEST_EXIT_METERS_PER_SEC;
    if (heightAt(distanceMeters, fast, launchAngle) < geometry.targetHeightMeters()) {
      throw new IllegalArgumentException("no exit speed reaches " + distanceMeters + " m");
    }
    for (int step = 0; step < BISECTION_STEPS; step++) {
      double middle = HALF * (slow + fast);
      if (heightAt(distanceMeters, middle, launchAngle) < geometry.targetHeightMeters()) {
        slow = middle;
      } else {
        fast = middle;
      }
    }
    return HALF * (slow + fast);
  }

  private double heightAt(double distanceMeters, double exitSpeed, double launchAngle) {
    return fly(distanceMeters, exitSpeed, launchAngle).heightMeters();
  }

  private void flyUntilCrossing(double distanceMeters) {
    double previousX = piece.x;
    double previousZ = piece.z;
    double previousTime = piece.timeSeconds;
    while (piece.x < distanceMeters) {
      if (fellToCarpet() || piece.timeSeconds > LONGEST_FLIGHT_SECONDS) {
        crossing.fellShort();
        return;
      }
      previousX = piece.x;
      previousZ = piece.z;
      previousTime = piece.timeSeconds;
      flight.step(piece);
    }
    double fraction = (distanceMeters - previousX) / (piece.x - previousX);
    crossing.reachedAt(
        previousZ + fraction * (piece.z - previousZ),
        previousTime + fraction * (piece.timeSeconds - previousTime),
        piece.vz);
  }

  private boolean fellToCarpet() {
    return piece.z < CARPET_METERS && piece.vz < LEVEL;
  }

  private void requireDescending(double distanceMeters) {
    if (crossing.verticalSpeedMetersPerSec() >= LEVEL) {
      throw new IllegalArgumentException(
          "the piece is still rising at " + distanceMeters + " m; steepen the hood there");
    }
  }
}
