package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;

/** A component that never moves, kept so the array matches the model's order. */
public class FixedComponent implements ComponentPoseSource {
  private final Pose3d pose;

  public FixedComponent(Pose3d pose) {
    this.pose = pose;
  }

  @Override
  public Pose3d componentPose() {
    return pose;
  }
}
