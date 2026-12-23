package org.team11785.starforge.field;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Rotation2d;

/** The 2027 field frame: +X points at the blue wall, so blue drivers look along −X. */
class DriverPerspectiveTest {
  private static final double EPSILON = 1e-9;

  private final DriverPerspective blue = new DriverPerspective(new FakeAlliance(false));
  private final DriverPerspective red = new DriverPerspective(new FakeAlliance(true));

  @Test
  void aRobotFacingAwayFromItsDriversLooksStraight() {
    assertEquals(0.0, blue.headingSeenByDriver(Rotation2d.PI).getRadians(), EPSILON);
    assertEquals(0.0, red.headingSeenByDriver(Rotation2d.ZERO).getRadians(), EPSILON);
  }

  @Test
  void blueDrivesTowardNegativeXAndRedTowardPositiveX() {
    assertEquals(-1.0, blue.forwardHeading().getCos(), EPSILON);
    assertEquals(1.0, red.forwardHeading().getCos(), EPSILON);
  }

  @Test
  void theFieldSignAgreesWithTheForwardHeading() {
    assertEquals(blue.forwardHeading().getCos(), blue.fieldSign(), EPSILON);
    assertEquals(red.forwardHeading().getCos(), red.fieldSign(), EPSILON);
  }
}
