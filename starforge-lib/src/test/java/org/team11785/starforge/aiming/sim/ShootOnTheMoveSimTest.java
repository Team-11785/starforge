package org.team11785.starforge.aiming.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.DragDrift;
import org.team11785.starforge.aiming.HubShooter;
import org.team11785.starforge.aiming.MovingShotSolution;
import org.team11785.starforge.aiming.PieceDrift;
import org.team11785.starforge.aiming.ShootOnTheMove;
import org.team11785.starforge.aiming.ShotMap;
import org.team11785.starforge.aiming.UndampedDrift;
import org.team11785.starforge.aiming.VirtualTargetSettings;
import org.team11785.starforge.aiming.ballistic.DragModel;
import org.team11785.starforge.aiming.ballistic.ProjectileFlight;
import org.team11785.starforge.simulation.gamepiece.LaunchKinematics;
import org.team11785.starforge.simulation.gamepiece.ProjectileStart;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.geometry.Translation3d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Fires shots from a moving, spinning robot and checks where they come down. Each (distance, robot
 * speed) cell fires eight drive directions, with and without a 1.5 rad/s spin, from a turret set
 * exactly to the solution, through {@code LaunchKinematics} and a plain-Java flight. A shot whose
 * virtual target falls outside the shot map is one the ready gate refuses (OUT_OF_RANGE), so it is
 * counted apart. The tables are printed for page 28.
 */
class ShootOnTheMoveSimTest {
  private static final double[] DISTANCES_METERS = {2.0, 3.0, 4.0, 5.0};
  private static final double[] ROBOT_SPEEDS_METERS_PER_SEC = {0.0, 1.0, 2.0, 3.0};
  private static final double[] SPINS_RAD_PER_SEC = {0.0, 1.5};
  private static final int DRIVE_DIRECTIONS = 8;
  private static final double FULL_CIRCLE_DEGREES = 360.0;
  private static final double ROBOT_HEADING_DEGREES = 30.0;
  private static final double APPROACH_BEARING_DEGREES = 200.0;
  private static final Translation2d TURRET_ON_ROBOT = new Translation2d(-0.15, 0.1);
  private static final Translation3d EXIT_ON_ROBOT =
      new Translation3d(
          TURRET_ON_ROBOT.getX(), TURRET_ON_ROBOT.getY(), HubShooter.EXIT_HEIGHT_METERS);
  private static final double FULL_HIT_RATE = 1.0;
  private static final double VACUUM_MISS_METERS = 0.05;
  private static final double DRAG_AWARE_MISS_METERS = 0.12;
  private static final double TYPICAL_PIECE_SPEED_METERS_PER_SEC = 7.0;
  private static final PieceDrift UNDAMPED = new UndampedDrift();
  private static final int SLOWEST = 0;
  private static final int FASTEST = ROBOT_SPEEDS_METERS_PER_SEC.length - 1;

  @Test
  void everyInRangeShotHitsWithDrag() {
    CellTally[][] table = table(HubShooter.drag(), true);
    System.out.println("Compensated, with drag:\n" + tableText(table));

    for (CellTally[] row : table) {
      for (CellTally cell : row) {
        assertEquals(FULL_HIT_RATE, cell.hitRate(), cell.text());
      }
    }
  }

  @Test
  void knowingTheDragRemovesMostOfTheMiss() {
    PieceDrift drift = DragDrift.from(HubShooter.drag(), TYPICAL_PIECE_SPEED_METERS_PER_SEC);
    CellTally[][] table = table(HubShooter.drag(), true, drift);
    System.out.println("Compensated for drag:\n" + tableText(table));

    for (CellTally[] row : table) {
      for (CellTally cell : row) {
        assertTrue(cell.worstMissMeters() < DRAG_AWARE_MISS_METERS, cell.text());
      }
    }
  }

  @Test
  void inVacuumTheCompensationIsNearlyExact() {
    CellTally[][] table = table(DragModel.NONE, true);
    System.out.println("Compensated, no drag:\n" + tableText(table));

    for (CellTally[] row : table) {
      for (CellTally cell : row) {
        assertTrue(cell.worstMissMeters() < VACUUM_MISS_METERS, cell.text());
      }
    }
  }

  @Test
  void aimingAtTheRealTargetMissesWhileMoving() {
    CellTally[][] table = table(HubShooter.drag(), false);
    System.out.println("Uncompensated (aim at the real target), with drag:\n" + tableText(table));

    for (CellTally[] row : table) {
      assertEquals(FULL_HIT_RATE, row[SLOWEST].hitRate());
      assertEquals(0, row[FASTEST].hits());
    }
  }

  private static CellTally[][] table(DragModel drag, boolean compensate) {
    return table(drag, compensate, UNDAMPED);
  }

  private static CellTally[][] table(DragModel drag, boolean compensate, PieceDrift drift) {
    ShotMap map =
        HubShooter.model(drag)
            .generateMap(
                HubShooter.NEAREST_METERS, HubShooter.FARTHEST_METERS, HubShooter.MAP_STEP_METERS);
    ShotLanding landing =
        new ShotLanding(new ProjectileFlight(drag), HubShooter.TARGET_HEIGHT_METERS);
    CellTally[][] cells =
        new CellTally[DISTANCES_METERS.length][ROBOT_SPEEDS_METERS_PER_SEC.length];
    for (int d = 0; d < DISTANCES_METERS.length; d++) {
      for (int s = 0; s < ROBOT_SPEEDS_METERS_PER_SEC.length; s++) {
        cells[d][s] = new CellTally();
        fireCell(
            cells[d][s],
            map,
            landing,
            DISTANCES_METERS[d],
            ROBOT_SPEEDS_METERS_PER_SEC[s],
            compensate,
            drift);
      }
    }
    return cells;
  }

  private static void fireCell(
      CellTally cell,
      ShotMap map,
      ShotLanding landing,
      double distance,
      double speed,
      boolean compensate,
      PieceDrift drift) {
    for (int direction = 0; direction < DRIVE_DIRECTIONS; direction++) {
      for (double spin : SPINS_RAD_PER_SEC) {
        Rotation2d drive =
            Rotation2d.fromDegrees(FULL_CIRCLE_DEGREES * direction / DRIVE_DIRECTIONS);
        ChassisVelocities fieldSpeeds =
            new ChassisVelocities(speed * drive.getCos(), speed * drive.getSin(), spin);
        fireOne(cell, map, landing, robotAt(distance), fieldSpeeds, compensate, drift);
      }
    }
  }

  private static void fireOne(
      CellTally cell,
      ShotMap map,
      ShotLanding landing,
      Pose2d robot,
      ChassisVelocities fieldSpeeds,
      boolean compensate,
      PieceDrift drift) {
    ShootOnTheMove solver =
        new ShootOnTheMove(
            map, HubShooter.target(), TURRET_ON_ROBOT, VirtualTargetSettings.DEFAULT, drift);
    MovingShotSolution shot =
        solver.solve(robot, compensate ? fieldSpeeds : new ChassisVelocities());
    if (shot.distanceMeters() < map.minimumDistanceMeters()
        || shot.distanceMeters() > map.maximumDistanceMeters()) {
      cell.addOutOfRange();
      return;
    }
    Translation2d landed = landing.landingOf(launch(robot, fieldSpeeds, shot));
    double miss =
        landed == null ? Double.POSITIVE_INFINITY : landed.getDistance(HubShooter.TARGET_CENTER);
    cell.addInRange(miss, HubShooter.TARGET_RADIUS_METERS);
  }

  private static ProjectileStart launch(
      Pose2d robot, ChassisVelocities fieldSpeeds, MovingShotSolution shot) {
    double turretYawOnRobot = shot.fieldHeadingRadians() - robot.getRotation().getRadians();
    return LaunchKinematics.start(
        robot,
        fieldSpeeds,
        ShotExitPose.on(EXIT_ON_ROBOT, turretYawOnRobot, shot.hoodRadians()),
        shot.flywheelRadiansPerSecond() * HubShooter.EXIT_SPEED_PER_FLYWHEEL_SPEED);
  }

  /** The robot's center placed so its turret is {@code distance} from the target. */
  private static Pose2d robotAt(double distance) {
    Rotation2d heading = Rotation2d.fromDegrees(ROBOT_HEADING_DEGREES);
    Translation2d turret =
        HubShooter.TARGET_CENTER.plus(
            new Translation2d(distance, Rotation2d.fromDegrees(APPROACH_BEARING_DEGREES)));
    return new Pose2d(turret.minus(TURRET_ON_ROBOT.rotateBy(heading)), heading);
  }

  private static String tableText(CellTally[][] cells) {
    StringBuilder text = new StringBuilder("| distance m |");
    for (double speed : ROBOT_SPEEDS_METERS_PER_SEC) {
      text.append(String.format(" %.0f m/s: hits/in range, worst miss, out of range |", speed));
    }
    for (int d = 0; d < DISTANCES_METERS.length; d++) {
      text.append(String.format("%n| %.0f |", DISTANCES_METERS[d]));
      for (CellTally cell : cells[d]) {
        text.append(' ').append(cell.text()).append(" |");
      }
    }
    return text.toString();
  }
}
