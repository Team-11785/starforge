package org.team11785.starforge.vision.sim;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.RobotPoseSource;
import org.team11785.starforge.vision.VisionClock;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;
import org.wpilib.fields.FieldTag;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;

/**
 * A simple simulated camera with no native code: it works out which tags of the field layout are in
 * view from the robot's true pose and reports that pose with Gaussian noise that grows with the tag
 * distance squared. One frame per loop. Use it in unit tests and when PhotonVision's simulator is
 * too heavy; {@code VisionIOPhotonVisionSim} renders real images instead.
 */
public class VisionIOTagSim implements VisionIO {
  private static final int SINGLE_TAG = 1;
  private static final int[] NO_TAGS = {};
  private static final PoseObservation[] NO_OBSERVATIONS = {};
  private static final double CLOCK_EPSILON = 1e-6;
  private static final double NO_AMBIGUITY = 0.0;
  private static final double FLOOR_HEIGHT_METERS = 0.0;

  private final RobotPoseSource truePose;
  private final Transform3d robotToCamera;
  private final List<FieldTag> tags;
  private final SimCameraSpec spec;
  private final TagVisibility visibility;
  private final VisionClock clock;
  private final Random noise;
  private final List<Integer> visibleIds = new ArrayList<>();
  private final Queue<SimFrame> framesInFlight = new ArrayDeque<>();

  /**
   * @param tags the field layout's tags ({@code fieldLayout.getTags()})
   * @param noise seeded for repeatable tests
   */
  public VisionIOTagSim(
      RobotPoseSource truePose,
      Transform3d robotToCamera,
      List<FieldTag> tags,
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
    inputs.tagIds = NO_TAGS;
    inputs.poseObservations = NO_OBSERVATIONS;
    framesInFlight.add(takeFrame());
    while (hasArrived(framesInFlight.peek())) {
      SimFrame frame = framesInFlight.remove();
      inputs.tagIds = frame.tagIds();
      inputs.poseObservations = frame.observations();
    }
  }

  private boolean hasArrived(SimFrame frame) {
    return frame != null
        && clock.nowSeconds() - frame.takenAtSeconds() >= spec.latencySeconds() - CLOCK_EPSILON;
  }

  private SimFrame takeFrame() {
    Pose2d robot = truePose.robotPose();
    double averageDistance = collectVisibleTags(new Pose3d(robot).transformBy(robotToCamera));
    PoseObservation[] observations =
        visibleIds.isEmpty()
            ? NO_OBSERVATIONS
            : new PoseObservation[] {noisyObservation(robot, averageDistance)};
    return new SimFrame(clock.nowSeconds(), visibleTagIds(), observations);
  }

  /**
   * @return the average camera-to-tag distance of the visible tags, 0 when none are
   */
  private double collectVisibleTags(Pose3d cameraPose) {
    visibleIds.clear();
    double totalMeters = 0.0;
    for (FieldTag tag : tags) {
      if (visibility.canSee(cameraPose, tag.getPose())) {
        visibleIds.add(tag.getID());
        totalMeters += visibility.distanceMeters(cameraPose, tag.getPose());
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
        clock.nowSeconds(),
        noisyPose,
        tagCount == SINGLE_TAG ? spec.singleTagAmbiguity() : NO_AMBIGUITY,
        tagCount,
        averageDistanceMeters,
        PoseObservationType.PHOTONVISION);
  }
}
