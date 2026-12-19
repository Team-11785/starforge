package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.aiming.HubShooter;
import org.team11785.starforge.aiming.ballistic.ProjectileFlight;
import org.team11785.starforge.aiming.ready.ShotBlocker;
import org.team11785.starforge.aiming.sim.ShotLanding;

class TurretShooterSuperstructureTest {
  private static final Pose2d START = new Pose2d(1.6, 2.2, Rotation2d.fromDegrees(10.0));
  private static final ChassisSpeeds STRAFING = new ChassisSpeeds(0.4, 1.2, 0.6);
  private static final int MAX_LOOPS = 150;
  private static final int SETTLE_LOOPS = 25;

  private final TurretShooterSuperstructure robot = new TurretShooterSuperstructure(START);
  private final ShotLanding landing =
      new ShotLanding(new ProjectileFlight(HubShooter.drag()), HubShooter.TARGET_HEIGHT_METERS);

  @Test
  void shootingWhileStrafingOpensTheGateAndHits() {
    robot.drive(STRAFING);
    robot.follower.request(robot.shooting);

    int loops = robot.loopUntilReady(MAX_LOOPS);
    Translation2d landed = landing.landingOf(robot.fire());

    assertNotEquals(TurretShooterSuperstructure.NOT_REACHED, loops);
    assertNotNull(landed);
    double miss = landed.getDistance(HubShooter.TARGET_CENTER);
    System.out.printf("Example: ready after %d loops, miss %.3f m%n", loops, miss);
    assertTrue(miss <= HubShooter.TARGET_RADIUS_METERS, "miss " + miss);
  }

  @Test
  void theGateWaitsForTheFlywheelFirst() {
    robot.drive(STRAFING);
    robot.follower.request(robot.shooting);
    robot.loopUntilReady(MAX_LOOPS);

    assertTrue(robot.blockers.changes().contains(ShotBlocker.FLYWHEEL));
    assertEquals(
        ShotBlocker.NONE, robot.blockers.changes().get(robot.blockers.changes().size() - 1));
  }

  @Test
  void theFollowerArrivesInShootingAndKeepsAiming() {
    robot.drive(STRAFING);
    robot.follower.request(robot.shooting);
    robot.loopUntilReady(MAX_LOOPS);
    for (int i = 0; i < SETTLE_LOOPS; i++) {
      robot.loop();
    }

    assertTrue(robot.follower.isAt(robot.shooting));
    assertTrue(robot.aimer.ready());
  }

  @Test
  void stowingStopsTheFlywheelAndParksTheTurret() {
    robot.drive(STRAFING);
    robot.follower.request(robot.shooting);
    robot.loopUntilReady(MAX_LOOPS);
    robot.follower.request(robot.stow);
    for (int i = 0; i < MAX_LOOPS; i++) {
      robot.loop();
    }

    assertTrue(robot.follower.isAt(robot.stow));
    assertFalse(robot.aimer.ready());
  }
}
