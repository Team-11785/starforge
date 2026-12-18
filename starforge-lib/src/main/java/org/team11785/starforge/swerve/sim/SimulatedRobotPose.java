package org.team11785.starforge.swerve.sim;

import edu.wpi.first.math.geometry.Pose2d;
import org.ironmaple.simulation.drivesims.AbstractDriveTrainSimulation;
import org.team11785.starforge.vision.RobotPoseSource;

/**
 * Where the simulated robot really is: the physics body's pose, with wheel slip and collisions.
 * Odometry starts wherever the robot code says, and has to find this pose from the tags.
 */
public class SimulatedRobotPose implements RobotPoseSource {
  private final AbstractDriveTrainSimulation drivetrain;

  public SimulatedRobotPose(AbstractDriveTrainSimulation drivetrain) {
    this.drivetrain = drivetrain;
  }

  @Override
  public Pose2d robotPose() {
    return drivetrain.getSimulatedDriveTrainPose();
  }
}
