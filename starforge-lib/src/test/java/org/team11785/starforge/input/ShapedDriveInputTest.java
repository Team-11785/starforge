package org.team11785.starforge.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.geometry.Translation2d;
import org.junit.jupiter.api.Test;

class ShapedDriveInputTest {
  private static final double EPSILON = 1e-9;
  private static final double DEADBAND = 0.1;

  private final FakeDriveInput raw = new FakeDriveInput();
  private final ShapedDriveInput shaped = new ShapedDriveInput(raw, DEADBAND);

  @Test
  void sticksInsideTheDeadbandAreStill() {
    raw.forward = 0.05;
    raw.left = -0.05;
    raw.counterClockwise = 0.09;

    assertEquals(0.0, shaped.forward(), EPSILON);
    assertEquals(0.0, shaped.left(), EPSILON);
    assertEquals(0.0, shaped.counterClockwise(), EPSILON);
  }

  @Test
  void translationMatchesJoystickShaping() {
    raw.forward = 0.6;
    raw.left = -0.3;
    Translation2d expected = JoystickShaping.shapeTranslation(0.6, -0.3, DEADBAND);

    assertEquals(expected.getX(), shaped.forward(), EPSILON);
    assertEquals(expected.getY(), shaped.left(), EPSILON);
  }

  @Test
  void rotationMatchesJoystickShapingAndKeepsItsSign() {
    raw.counterClockwise = -0.7;

    assertEquals(JoystickShaping.shapeAxis(-0.7, DEADBAND), shaped.counterClockwise(), EPSILON);
  }

  @Test
  void fullStickIsFullSpeed() {
    raw.forward = 1.0;

    assertEquals(1.0, shaped.forward(), EPSILON);
    assertEquals(0.0, shaped.left(), EPSILON);
  }
}
