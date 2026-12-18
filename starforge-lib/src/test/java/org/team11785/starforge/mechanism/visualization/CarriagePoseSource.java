package org.team11785.starforge.mechanism.visualization;

import edu.wpi.first.math.geometry.Pose3d;
import org.team11785.starforge.mechanism.elevator.ElevatorPoses;

/** The carriage pose, the way {@code Elevator.mountPose} exposes it on the robot. */
class CarriagePoseSource implements ComponentPoseSource {
  private final ElevatorPoses poses;

  CarriagePoseSource(ElevatorPoses poses) {
    this.poses = poses;
  }

  @Override
  public Pose3d componentPose() {
    return poses.carriagePose();
  }
}
