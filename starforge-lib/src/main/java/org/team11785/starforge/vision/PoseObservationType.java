package org.team11785.starforge.vision;

/** How a camera worked out a robot pose. */
public enum PoseObservationType {
  /** Limelight full 3D solve from the tags alone. */
  MEGATAG_1,

  /** Limelight solve that takes the robot's heading as given, so only x and y are measured. */
  MEGATAG_2,

  /** PhotonVision solve (also what the simulated camera produces). */
  PHOTONVISION
}
