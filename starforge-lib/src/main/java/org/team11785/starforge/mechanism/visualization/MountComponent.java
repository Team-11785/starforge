package org.team11785.starforge.mechanism.visualization;

import org.team11785.starforge.mechanism.mount.MechanismMount;
import org.wpilib.math.geometry.Pose3d;

/** A component drawn at a mount's pose: an elevator carriage, a pivot, a fixed part. */
public class MountComponent implements ComponentPoseSource {
  private final MechanismMount mount;

  public MountComponent(MechanismMount mount) {
    this.mount = mount;
  }

  @Override
  public Pose3d componentPose() {
    return mount.mountPose();
  }
}
