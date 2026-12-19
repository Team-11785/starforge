package org.team11785.starforge.mechanism.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TurretFrameTest {
  private static final double EPSILON = 1e-9;
  private static final double BACKWARD = Math.PI;

  @Test
  void subtractsTheRobotHeadingAndTheMountYaw() {
    TurretFrame frame = new TurretFrame(BACKWARD);

    double turret = frame.turretAngleFor(Math.toRadians(90.0), Math.toRadians(30.0));

    assertEquals(Math.toRadians(60.0) - BACKWARD, turret, EPSILON);
    assertEquals(Math.toRadians(90.0), frame.fieldAngleOf(turret, Math.toRadians(30.0)), EPSILON);
  }

  @Test
  void turnsAgainstTheRobotSpinToHoldAFieldDirection() {
    TurretFrame frame = new TurretFrame(0.0);

    assertEquals(-2.0, frame.turretRateFor(0.0, 2.0), EPSILON);
    assertEquals(0.5, frame.turretRateFor(2.5, 2.0), EPSILON);
  }
}
