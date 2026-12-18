package org.team11785.starforge.vision.photon;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Transform3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.photonvision.PhotonCamera;
import org.photonvision.targeting.MultiTargetPNPResult;
import org.photonvision.targeting.PhotonPipelineResult;
import org.photonvision.targeting.PhotonTrackedTarget;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.TargetObservation;
import org.team11785.starforge.vision.io.TagIds;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;

/**
 * A camera running PhotonVision. Uses the coprocessor's multi-tag solve when it has one, and solves
 * a single tag here otherwise. PhotonVision timestamps are already capture times in FPGA seconds.
 */
public class VisionIOPhotonVision implements VisionIO {
  private static final int SINGLE_TAG = 1;

  private final PhotonCamera camera;
  private final Transform3d robotToCamera;
  private final AprilTagFieldLayout fieldLayout;
  private final List<PoseObservation> observations = new ArrayList<>();
  private final Set<Integer> tagIds = new TreeSet<>();

  /**
   * @param camera the camera as named in the PhotonVision UI
   * @param robotToCamera where the camera sits on the robot
   */
  public VisionIOPhotonVision(
      PhotonCamera camera, Transform3d robotToCamera, AprilTagFieldLayout fieldLayout) {
    this.camera = camera;
    this.robotToCamera = robotToCamera;
    this.fieldLayout = fieldLayout;
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    inputs.connected = camera.isConnected();
    observations.clear();
    tagIds.clear();
    for (PhotonPipelineResult result : camera.getAllUnreadResults()) {
      inputs.latestTargetObservation = targetObservation(result);
      addObservation(result);
    }
    inputs.poseObservations = observations.toArray(new PoseObservation[0]);
    inputs.tagIds = TagIds.toArray(tagIds);
  }

  private void addObservation(PhotonPipelineResult result) {
    if (result.multitagResult.isPresent()) {
      observations.add(multiTagObservation(result, result.multitagResult.get()));
      addTagIds(result.multitagResult.get());
    } else if (result.hasTargets()) {
      addSingleTagObservation(result);
    }
  }

  private static TargetObservation targetObservation(PhotonPipelineResult result) {
    if (!result.hasTargets()) {
      return TargetObservation.NONE;
    }
    PhotonTrackedTarget best = result.getBestTarget();
    return new TargetObservation(
        Rotation2d.fromDegrees(best.getYaw()), Rotation2d.fromDegrees(best.getPitch()));
  }

  private PoseObservation multiTagObservation(
      PhotonPipelineResult result, MultiTargetPNPResult multiTag) {
    return new PoseObservation(
        result.getTimestampSeconds(),
        robotPoseFrom(multiTag.estimatedPose.best),
        multiTag.estimatedPose.ambiguity,
        multiTag.fiducialIDsUsed.size(),
        averageTagDistanceMeters(result.targets),
        PoseObservationType.PHOTONVISION);
  }

  private void addSingleTagObservation(PhotonPipelineResult result) {
    PhotonTrackedTarget target = result.targets.get(0);
    Optional<Pose3d> tagPose = fieldLayout.getTagPose(target.fiducialId);
    if (tagPose.isEmpty()) {
      return;
    }
    Transform3d fieldToCamera = fieldToTag(tagPose.get()).plus(target.bestCameraToTarget.inverse());
    observations.add(
        new PoseObservation(
            result.getTimestampSeconds(),
            robotPoseFrom(fieldToCamera),
            target.poseAmbiguity,
            SINGLE_TAG,
            target.bestCameraToTarget.getTranslation().getNorm(),
            PoseObservationType.PHOTONVISION));
    tagIds.add(target.fiducialId);
  }

  private Pose3d robotPoseFrom(Transform3d fieldToCamera) {
    Transform3d fieldToRobot = fieldToCamera.plus(robotToCamera.inverse());
    return new Pose3d(fieldToRobot.getTranslation(), fieldToRobot.getRotation());
  }

  private static Transform3d fieldToTag(Pose3d tagPose) {
    return new Transform3d(tagPose.getTranslation(), tagPose.getRotation());
  }

  private static double averageTagDistanceMeters(List<PhotonTrackedTarget> targets) {
    double totalMeters = 0.0;
    for (PhotonTrackedTarget target : targets) {
      totalMeters += target.bestCameraToTarget.getTranslation().getNorm();
    }
    return totalMeters / targets.size();
  }

  private void addTagIds(MultiTargetPNPResult multiTag) {
    for (short id : multiTag.fiducialIDsUsed) {
      tagIds.add((int) id);
    }
  }
}
