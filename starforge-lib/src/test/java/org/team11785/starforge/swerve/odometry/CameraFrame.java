package org.team11785.starforge.swerve.odometry;

import org.wpilib.math.geometry.Pose2d;

/** A camera's pose and when its picture was taken. */
record CameraFrame(Pose2d pose, double takenAtSeconds) {}
