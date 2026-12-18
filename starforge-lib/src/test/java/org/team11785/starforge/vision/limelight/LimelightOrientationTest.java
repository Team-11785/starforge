package org.team11785.starforge.vision.limelight;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import edu.wpi.first.math.geometry.Rotation2d;
import org.junit.jupiter.api.Test;

class LimelightOrientationTest {
  private static final double YAW_DEGREES = -30.0;
  private static final double EPSILON = 1e-9;

  @Test
  void fillingReusesTheGivenArray() {
    double[] orientation = new double[LimelightBotpose.orientationLength()];
    LimelightBotpose.fillOrientation(orientation, Rotation2d.fromDegrees(YAW_DEGREES));
    assertArrayEquals(new double[] {YAW_DEGREES, 0.0, 0.0, 0.0, 0.0, 0.0}, orientation, EPSILON);
  }
}
