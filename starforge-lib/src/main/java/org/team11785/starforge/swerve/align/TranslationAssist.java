package org.team11785.starforge.swerve.align;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** Adjusts the driver's field-relative translation in place, before it is sent to the drive. */
public interface TranslationAssist {
  void adjust(Pose2d robotPose, ChassisVelocities fieldSpeeds);
}
