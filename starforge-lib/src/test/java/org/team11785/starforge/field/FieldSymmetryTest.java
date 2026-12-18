package org.team11785.starforge.field;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import org.junit.jupiter.api.Test;

class FieldSymmetryTest {
  private static final double LENGTH_METERS = 16.54;
  private static final double WIDTH_METERS = 8.07;
  private static final double EPSILON = 1e-9;
  private static final Pose2d BLUE = new Pose2d(2.0, 1.0, Rotation2d.fromDegrees(30.0));

  @Test
  void rotationalTurnsHalfACircleAboutTheCenter() {
    Pose2d red = new RotationalFieldSymmetry(LENGTH_METERS, WIDTH_METERS).flip(BLUE);

    assertEquals(LENGTH_METERS - 2.0, red.getX(), EPSILON);
    assertEquals(WIDTH_METERS - 1.0, red.getY(), EPSILON);
    assertEquals(-150.0, red.getRotation().getDegrees(), EPSILON);
  }

  @Test
  void mirroredKeepsYAndReflectsHeading() {
    Pose2d red = new MirroredFieldSymmetry(LENGTH_METERS).flip(BLUE);

    assertEquals(LENGTH_METERS - 2.0, red.getX(), EPSILON);
    assertEquals(1.0, red.getY(), EPSILON);
    assertEquals(150.0, red.getRotation().getDegrees(), EPSILON);
  }

  @Test
  void flippingTwiceGivesTheOriginal() {
    FieldSymmetry symmetry = new RotationalFieldSymmetry(LENGTH_METERS, WIDTH_METERS);

    Pose2d back = symmetry.flip(symmetry.flip(BLUE));

    assertEquals(BLUE.getX(), back.getX(), EPSILON);
    assertEquals(BLUE.getY(), back.getY(), EPSILON);
    assertEquals(BLUE.getRotation().getDegrees(), back.getRotation().getDegrees(), EPSILON);
  }
}
