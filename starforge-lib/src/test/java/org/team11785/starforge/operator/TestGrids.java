package org.team11785.starforge.operator;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import java.util.List;
import org.team11785.starforge.feedback.led.pattern.RgbColor;

/** A two-target grid small enough to check by eye. */
final class TestGrids {
  static final String BALL = "Ball";
  static final String BOX = "Box";
  static final String LOW = "Low";
  static final String HIGH = "High";
  static final Pose2d LOW_POSE = new Pose2d(1.5, 2.0, Rotation2d.kPi);
  static final Pose2d HIGH_POSE = new Pose2d(1.5, 3.0, Rotation2d.kPi);

  private TestGrids() {}

  static TargetGrid twoTargets() {
    return new TargetGridBuilder("Test \"grid\"", 1, 2)
        .piece(new PieceType(BALL, RgbColor.ORANGE))
        .piece(new PieceType(BOX, RgbColor.BLUE))
        .target(LOW, 0, 0, "Only", List.of(BALL, BOX), LOW_POSE, "ScoreLow")
        .target(HIGH, 0, 1, "Only", List.of(BOX), HIGH_POSE, "ScoreHigh")
        .build();
  }
}
