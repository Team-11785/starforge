package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;
import org.team11785.starforge.mechanism.elevator.ElevatorPoses;

/** One intermediate elevator stage, by its index in {@code ElevatorPoses} (innermost-driven 0). */
public class ElevatorStageComponent implements ComponentPoseSource {
  private final ElevatorPoses poses;
  private final int stageIndex;

  public ElevatorStageComponent(ElevatorPoses poses, int stageIndex) {
    this.poses = poses;
    this.stageIndex = stageIndex;
  }

  @Override
  public Pose3d componentPose() {
    return poses.stagePoses()[stageIndex];
  }
}
