package org.team11785.starforge.vision.photon;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.geometry.Transform3d;
import org.photonvision.PhotonCamera;
import org.photonvision.simulation.PhotonCameraSim;
import org.photonvision.simulation.SimCameraProperties;
import org.photonvision.simulation.VisionSystemSim;
import org.team11785.starforge.vision.RobotPoseSource;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;

/**
 * A simulated camera. PhotonVision renders the tags it would see from where the robot really is,
 * then the same code as a real PhotonVision camera turns them into poses. Needs PhotonVision's
 * native libraries, so it runs in robot sim, not in plain unit tests ({@code VisionIOTagSim} does).
 */
public class VisionIOPhotonVisionSim implements VisionIO {
  private final VisionSystemSim visionSim;
  private final RobotPoseSource truePose;
  private final VisionIOPhotonVision reader;

  /**
   * @param truePose where the simulated robot really is, not where odometry thinks it is
   * @param properties the camera model, for example {@code SimCameraProperties.LL2_960_720()}
   */
  public VisionIOPhotonVisionSim(
      String cameraName,
      Transform3d robotToCamera,
      AprilTagFieldLayout fieldLayout,
      RobotPoseSource truePose,
      SimCameraProperties properties) {
    this.truePose = truePose;
    PhotonCamera camera = new PhotonCamera(cameraName);
    visionSim = new VisionSystemSim(cameraName);
    visionSim.addAprilTags(fieldLayout);
    visionSim.addCamera(createCameraSim(camera, properties, fieldLayout), robotToCamera);
    reader = new VisionIOPhotonVision(camera, robotToCamera, fieldLayout);
  }

  /** A Limelight 2 class camera at 960x720, which is what the Orion robots used. */
  public VisionIOPhotonVisionSim(
      String cameraName,
      Transform3d robotToCamera,
      AprilTagFieldLayout fieldLayout,
      RobotPoseSource truePose) {
    this(cameraName, robotToCamera, fieldLayout, truePose, SimCameraProperties.LL2_960_720());
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    visionSim.update(truePose.robotPose());
    reader.updateInputs(inputs);
  }

  /** No video streams: they cost CPU and open ports that clash when several sims run at once. */
  private static PhotonCameraSim createCameraSim(
      PhotonCamera camera, SimCameraProperties properties, AprilTagFieldLayout fieldLayout) {
    PhotonCameraSim cameraSim = new PhotonCameraSim(camera, properties, fieldLayout);
    cameraSim.enableRawStream(false);
    cameraSim.enableProcessedStream(false);
    cameraSim.enableDrawWireframe(false);
    return cameraSim;
  }
}
