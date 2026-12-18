package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;

/** Where one CAD component is, robot-relative, this loop. */
public interface ComponentPoseSource {
  Pose3d componentPose();
}
