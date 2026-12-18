package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/** The driver's translation as it is. */
public class DriverTranslation implements TranslationAssist {
  @Override
  public void adjust(Pose2d robotPose, ChassisSpeeds fieldSpeeds) {}
}
