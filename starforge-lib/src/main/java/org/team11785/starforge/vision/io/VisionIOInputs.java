package org.team11785.starforge.vision.io;

import org.littletonrobotics.junction.AutoLog;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.TargetObservation;

/** What one camera reports each loop: every pose solved since the last loop and the tags seen. */
@AutoLog
public class VisionIOInputs {
  public boolean connected = false;
  public TargetObservation latestTargetObservation = TargetObservation.NONE;
  public PoseObservation[] poseObservations = new PoseObservation[0];
  public int[] tagIds = new int[0];
}
