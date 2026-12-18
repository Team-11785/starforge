package org.team11785.starforge.mechanism.mount;

import edu.wpi.first.math.geometry.Pose3d;

/** A mount on the robot frame itself. */
public class FixedMount implements MechanismMount {
  private final Pose3d pose;

  public FixedMount(Pose3d pose) {
    this.pose = pose;
  }

  @Override
  public Pose3d mountPose() {
    return pose;
  }
}
