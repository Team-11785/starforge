package org.team11785.starforge.superstructure;

import org.team11785.starforge.aiming.MovingShotSolution;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/** A joint whose goal, while it is set to follow the shot, comes from the live solution. */
interface ShotFollower {
  /** The state goal that means "follow the shot solution every loop". */
  double FOLLOW_THE_SHOT = Double.NaN;

  void follow(MovingShotSolution shot, Pose2d robot, ChassisVelocities fieldSpeeds);
}
