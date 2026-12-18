package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.configs.MountPoseConfigs;

/** How a Pigeon 2 sits on the robot, in degrees, as Phoenix Tuner X's mount calibration reports. */
public record GyroMountPose(double yawDegrees, double pitchDegrees, double rollDegrees) {
  public static final GyroMountPose FLAT_FACING_FORWARD = new GyroMountPose(0.0, 0.0, 0.0);

  public MountPoseConfigs toMountPoseConfigs() {
    return new MountPoseConfigs()
        .withMountPoseYaw(yawDegrees)
        .withMountPosePitch(pitchDegrees)
        .withMountPoseRoll(rollDegrees);
  }
}
