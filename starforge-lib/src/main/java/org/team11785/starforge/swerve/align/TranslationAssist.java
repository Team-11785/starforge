package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/** Adjusts the driver's field-relative translation in place, before it is sent to the drive. */
public interface TranslationAssist {
  void adjust(Pose2d robotPose, ChassisSpeeds fieldSpeeds);
}
