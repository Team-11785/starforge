package org.ironmaple.utils;

import java.util.Optional;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchState;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.geometry.Translation3d;

/**
 * Alliance flips in the 2027 field frame: the origin is the field center and +X points at the blue
 * alliance wall, so the other alliance's pose is the same pose turned half a turn about the origin.
 */
public class FieldMirroringUtils {
  public static final double HALF_FIELD_LENGTH_METERS = 17.548 / 2.0;
  public static final double HALF_FIELD_WIDTH_METERS = 8.052 / 2.0;

  public static Rotation2d toCurrentAllianceRotation(Rotation2d rotationAtBlueSide) {
    return isSidePresentedAsRed() ? flip(rotationAtBlueSide) : rotationAtBlueSide;
  }

  public static Rotation2d flip(Rotation2d rotation) {
    return rotation.plus(Rotation2d.PI);
  }

  public static Translation2d toCurrentAllianceTranslation(Translation2d translationAtBlueSide) {
    return isSidePresentedAsRed() ? flip(translationAtBlueSide) : translationAtBlueSide;
  }

  public static Translation2d flip(Translation2d translation) {
    return translation.unaryMinus();
  }

  public static Pose3d flip(Pose3d toFlip) {
    return new Pose3d(
        new Translation3d(-toFlip.getX(), -toFlip.getY(), toFlip.getZ()),
        toFlip.getRotation().rotateBy(new Rotation3d(Rotation2d.PI)));
  }

  public static Translation3d toCurrentAllianceTranslation(Translation3d translation3dAtBlueSide) {
    final Translation2d translation3dAtCurrentAlliance =
        toCurrentAllianceTranslation(translation3dAtBlueSide.toTranslation2d());
    if (isSidePresentedAsRed())
      return new Translation3d(
          translation3dAtCurrentAlliance.getX(),
          translation3dAtCurrentAlliance.getY(),
          translation3dAtBlueSide.getZ());
    return translation3dAtBlueSide;
  }

  public static Pose2d toCurrentAlliancePose(Pose2d poseAtBlueSide) {
    return new Pose2d(
        toCurrentAllianceTranslation(poseAtBlueSide.getTranslation()),
        toCurrentAllianceRotation(poseAtBlueSide.getRotation()));
  }

  public static boolean isSidePresentedAsRed() {
    final Optional<Alliance> alliance = MatchState.getAlliance();
    return alliance.isPresent() && alliance.get().equals(Alliance.RED);
  }

  public static Rotation2d getCurrentAllianceDriverStationFacing() {
    return toCurrentAllianceRotation(Rotation2d.PI);
  }
}
