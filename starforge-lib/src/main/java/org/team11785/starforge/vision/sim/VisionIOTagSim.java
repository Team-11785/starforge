package org.team11785.starforge.vision.sim;

import edu.wpi.first.apriltag.AprilTag;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.RobotPoseSource;
import org.team11785.starforge.vision.VisionClock;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;

/**
 * A simple simulated camera with no native code: it works out which tags of the field layout are in
 * view from the robot's true pose and reports that pose with Gaussian noise that grows with the tag
 * distance squared. One frame per loop. Use it in unit tests and when PhotonVision's simulator is
 * too heavy; {@code VisionIOPhotonVisionSim} renders real images instead.
 */
public class VisionIOTagSim implements VisionIO {
  private static final int SINGLE_TAG = 1;
  private static final double NO_AMBIGUITY = 0.0;
  private static final double FLOOR_HEIGHT_METERS = 0.0;

  private final RobotPoseSource truePose;
  private final Transform3d robotToCamera;
  private final List<AprilTag> tags;
  private final SimCameraSpec spec;
  private final TagVisibility visibility;
  private final VisionClock clock;
  private final Random noise;
  private final List<Integer> visibleIds = new ArrayList<>();

  /**
   * @param tags the field layout's tags ({@code fieldLayout.getTags()})
   * @param noise seeded for repeatable tests
   */
  public VisionIOTagSim(
      RobotPoseSource truePose,
      Transform3d robotToCamera,
      List<AprilTag> tags,
      SimCameraSpec spec,
      VisionClock clock,
      Random noise) {
    this.truePose = truePose;
    this.robotToCamera = robotToCamera;
    this.tags = tags;
    this.spec = spec;
    this.visibility = new TagVisibility(spec);
    this.clock = clock;
    this.noise = noise;
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    inputs.connected = true;
    Pose2d robot = truePose.robotPose();
    Pose3d cameraPose = new Pose3d(robot).transformBy(robotToCamera);
    double averageDistance = collectVisibleTags(cameraPose);
    inputs.tagIds = visibleTagIds();
    inputs.poseObservations =
        visibleIds.isEmpty()
            ? new PoseObservation[0]
            : new PoseObservation[] {noisyObservation(robot, averageDistance)};
  }

  /**
   * @return the average camera-to-tag distance of the visible tags, 0 when none are
   */
  private double collectVisibleTags(Pose3d cameraPose) {
    visibleIds.clear();
    double totalMeters = 0.0;
    for (AprilTag tag : tags) {
      if (visibility.canSee(cameraPose, tag.pose)) {
        visibleIds.add(tag.ID);
        totalMeters += visibility.distanceMeters(cameraPose, tag.pose);
      }
    }
    return visibleIds.isEmpty() ? 0.0 : totalMeters / visibleIds.size();
  }

  private int[] visibleTagIds() {
    int[] ids = new int[visibleIds.size()];
    for (int i = 0; i < ids.length; i++) {
      ids[i] = visibleIds.get(i);
    }
    return ids;
  }

  private PoseObservation noisyObservation(Pose2d robot, double averageDistanceMeters) {
    int tagCount = visibleIds.size();
    double scale = averageDistanceMeters * averageDistanceMeters / tagCount;
    double linearSigma = spec.noiseAtOneMeterMeters() * scale;
    double headingSigma = spec.headingNoiseAtOneMeterRadians() * scale;
    Pose3d noisyPose =
        new Pose3d(
            robot.getX() + noise.nextGaussian() * linearSigma,
            robot.getY() + noise.nextGaussian() * linearSigma,
            FLOOR_HEIGHT_METERS,
            new Rotation3d(
                0.0, 0.0, robot.getRotation().getRadians() + noise.nextGaussian() * headingSigma));
    return new PoseObservation(
        clock.nowSeconds() - spec.latencySeconds(),
        noisyPose,
        tagCount == SINGLE_TAG ? spec.singleTagAmbiguity() : NO_AMBIGUITY,
        tagCount,
        averageDistanceMeters,
        PoseObservationType.PHOTONVISION);
  }
}
