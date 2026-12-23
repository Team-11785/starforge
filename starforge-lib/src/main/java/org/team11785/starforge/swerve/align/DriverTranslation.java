package org.team11785.starforge.swerve.align;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** The driver's translation as it is. */
public class DriverTranslation implements TranslationAssist {
  @Override
  public void adjust(Pose2d robotPose, ChassisVelocities fieldSpeeds) {}
}
