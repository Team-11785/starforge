package org.team11785.starforge.swerve.path;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.field.FieldSymmetry;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;

/**
 * Where a path goes, before it knows how fast. The poses' rotations are where the robot faces; the
 * two directions are where it travels, which on a swerve is a different thing.
 *
 * @param leaving the direction of travel out of the start
 * @param through points the path passes on the way, in order
 * @param arriving the direction of travel into the end
 */
public record PathShape(
    Pose2d start,
    Rotation2d leaving,
    List<Translation2d> through,
    Pose2d end,
    Rotation2d arriving) {

  /** Leaves straight for the first point and arrives straight from the last. */
  public static PathShape between(Pose2d start, List<Translation2d> through, Pose2d end) {
    Translation2d first = through.isEmpty() ? end.getTranslation() : through.get(0);
    Translation2d last =
        through.isEmpty() ? start.getTranslation() : through.get(through.size() - 1);
    return new PathShape(
        start,
        direction(start.getTranslation(), first),
        through,
        end,
        direction(last, end.getTranslation()));
  }

  /** The same path for the other alliance. */
  public PathShape flipped(FieldSymmetry symmetry) {
    List<Translation2d> flippedThrough = new ArrayList<>(through.size());
    for (Translation2d point : through) {
      flippedThrough.add(symmetry.flip(point));
    }
    return new PathShape(
        symmetry.flip(start),
        symmetry.flip(startOfTravel()).getRotation(),
        flippedThrough,
        symmetry.flip(end),
        symmetry.flip(endOfTravel()).getRotation());
  }

  /** The start, facing the way the robot travels. */
  Pose2d startOfTravel() {
    return new Pose2d(start.getTranslation(), leaving);
  }

  /** The end, facing the way the robot travels. */
  Pose2d endOfTravel() {
    return new Pose2d(end.getTranslation(), arriving);
  }

  private static Rotation2d direction(Translation2d from, Translation2d to) {
    return to.minus(from).getAngle().orElse(Rotation2d.ZERO);
  }
}
