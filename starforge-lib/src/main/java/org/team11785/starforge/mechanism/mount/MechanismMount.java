package org.team11785.starforge.mechanism.mount;

import edu.wpi.first.math.geometry.Pose3d;

/** Something a mechanism is attached to, as a robot-relative pose for AdvantageScope. */
public interface MechanismMount {
  Pose3d mountPose();
}
