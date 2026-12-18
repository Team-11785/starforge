package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;
import org.team11785.starforge.mechanism.mount.MechanismMount;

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
