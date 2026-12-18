package org.team11785.starforge.vision.trust;

import org.team11785.starforge.vision.PoseObservation;

/** How much to trust an accepted vision pose. */
public interface StdDevModel {
  /**
   * @param cameraStdDevFactor above 1 trusts this camera less than the others, below 1 more
   */
  void estimate(PoseObservation observation, double cameraStdDevFactor, VisionStdDevs out);
}
