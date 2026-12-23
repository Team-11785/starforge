package org.team11785.starforge.vision.limelight;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.RobotYawSource;
import org.team11785.starforge.vision.io.TagIds;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;
import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.drivers.vision.limelight.LimelightResults;

/**
 * A Limelight, or a camera Systemcore runs itself, through WPILib's driver. Every frame since the
 * last loop is read, with both its MegaTag1 and MegaTag2 pose, and the robot's heading is sent
 * every loop for MegaTag2.
 */
public class VisionIOLimelight implements VisionIO {
  private final Limelight camera;
  private final RobotYawSource yawSource;
  private final List<PoseObservation> observations = new ArrayList<>();
  private final Set<Integer> tagIds = new TreeSet<>();

  /**
   * @param camera built with its name and, unless the web UI holds it, its pose on the robot
   * @param yawSource the robot's field heading, sent to the camera for MegaTag2
   */
  public VisionIOLimelight(Limelight camera, RobotYawSource yawSource) {
    this.camera = camera;
    this.yawSource = yawSource;
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    camera.setRobotOrientation(yawSource.robotYaw().getDegrees());
    observations.clear();
    tagIds.clear();
    for (LimelightResults frame : camera.readResultsQueue()) {
      inputs.latestTargetObservation = LimelightObservations.target(frame);
      LimelightObservations.addPoses(frame, observations);
      LimelightObservations.addTagIds(frame, tagIds);
    }
    inputs.connected = camera.isConnected();
    inputs.poseObservations = observations.toArray(new PoseObservation[0]);
    inputs.tagIds = TagIds.toArray(tagIds);
  }
}
