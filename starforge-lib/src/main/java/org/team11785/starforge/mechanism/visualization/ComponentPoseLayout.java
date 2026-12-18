package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;

/**
 * A robot's moving components in the order its AdvantageScope model lists them. The pose array is
 * created once and refilled by {@link #update()}.
 */
public class ComponentPoseLayout {
  private final ComponentPoseSource[] sources;
  private final Pose3d[] poses;

  /** Sources in the model's component order: the first is component 0. */
  public ComponentPoseLayout(ComponentPoseSource... inModelOrder) {
    sources = inModelOrder.clone();
    poses = new Pose3d[sources.length];
    update();
  }

  public void update() {
    for (int index = 0; index < sources.length; index++) {
      poses[index] = sources[index].componentPose();
    }
  }

  /** The poses after the last update. The array is reused; copy it to keep it. */
  public Pose3d[] poses() {
    return poses;
  }
}
