package org.team11785.starforge.mechanism.pivot;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;
import org.team11785.starforge.mechanism.mount.MechanismMount;

/**
 * The robot-relative pose of a pivot's component. WPILib poses are immutable, so a new pose is
 * built only when the angle or the mount's pose changed; a pivot standing still allocates nothing.
 */
public class PivotPoses {
  private final MechanismMount mount;
  private final PivotVisualization visualization;
  private Pose3d pose = Pose3d.kZero;
  private Pose3d lastMountPose = null;
  private double lastAngleRadians = Double.NaN;

  public PivotPoses(MechanismMount mount, PivotVisualization visualization) {
    this.mount = mount;
    this.visualization = visualization;
  }

  public void update(double angleRadians) {
    Pose3d mountPose = mount.mountPose();
    if (mountPose == lastMountPose && angleRadians == lastAngleRadians) {
      return;
    }
    lastMountPose = mountPose;
    lastAngleRadians = angleRadians;
    Transform3d turn =
        new Transform3d(
            Translation3d.kZero,
            visualization.axis().rotation(visualization.componentAngle(angleRadians)));
    pose = mountPose.transformBy(visualization.axisFromMount()).transformBy(turn);
  }

  public Pose3d pose() {
    return pose;
  }
}
