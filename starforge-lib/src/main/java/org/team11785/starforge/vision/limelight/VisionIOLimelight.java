package org.team11785.starforge.vision.limelight;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.networktables.DoubleArrayPublisher;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.NetworkTablesJNI;
import edu.wpi.first.networktables.TimestampedDoubleArray;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.RobotYawSource;
import org.team11785.starforge.vision.TargetObservation;
import org.team11785.starforge.vision.io.TagIds;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputs;

/**
 * A Limelight, read straight from its NetworkTables entries, so no Limelight vendor library is
 * needed. Both MegaTag1 ({@code botpose_wpiblue}) and MegaTag2 ({@code botpose_orb_wpiblue}) are
 * read; every loop the robot's heading is sent for MegaTag2.
 *
 * <p>The camera's position on the robot is set in the Limelight web UI, not here.
 */
public class VisionIOLimelight implements VisionIO {
  /** {@code tl} changes every frame; no change for this long means the camera is gone. */
  private static final double DISCONNECTED_AFTER_SECONDS = 0.25;

  private static final double MICROSECONDS_PER_SECOND = 1e6;
  private static final double[] NO_POSE = new double[] {};

  private final NetworkTableInstance networkTables;
  private final RobotYawSource yawSource;
  private final double[] orientation = new double[LimelightBotpose.orientationLength()];
  private final List<PoseObservation> observations = new ArrayList<>();
  private final Set<Integer> tagIds = new TreeSet<>();
  private final DoubleArrayPublisher orientationPublisher;
  private final DoubleSubscriber latencySubscriber;
  private final DoubleSubscriber txSubscriber;
  private final DoubleSubscriber tySubscriber;
  private final DoubleArraySubscriber megaTag1Subscriber;
  private final DoubleArraySubscriber megaTag2Subscriber;

  /**
   * @param cameraName the name set in the Limelight web UI ("limelight" unless changed)
   * @param yawSource the robot's field heading, sent to the camera for MegaTag2
   */
  public VisionIOLimelight(
      NetworkTableInstance networkTables, String cameraName, RobotYawSource yawSource) {
    this.networkTables = networkTables;
    this.yawSource = yawSource;
    NetworkTable table = networkTables.getTable(cameraName);
    orientationPublisher = table.getDoubleArrayTopic("robot_orientation_set").publish();
    latencySubscriber = table.getDoubleTopic("tl").subscribe(0.0);
    txSubscriber = table.getDoubleTopic("tx").subscribe(0.0);
    tySubscriber = table.getDoubleTopic("ty").subscribe(0.0);
    megaTag1Subscriber = table.getDoubleArrayTopic("botpose_wpiblue").subscribe(NO_POSE);
    megaTag2Subscriber = table.getDoubleArrayTopic("botpose_orb_wpiblue").subscribe(NO_POSE);
  }

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    inputs.connected = secondsSinceLastFrame() < DISCONNECTED_AFTER_SECONDS;
    inputs.latestTargetObservation =
        new TargetObservation(
            Rotation2d.fromDegrees(txSubscriber.get()), Rotation2d.fromDegrees(tySubscriber.get()));
    sendRobotYaw();
    observations.clear();
    tagIds.clear();
    readBotposes(megaTag1Subscriber, PoseObservationType.MEGATAG_1);
    readBotposes(megaTag2Subscriber, PoseObservationType.MEGATAG_2);
    inputs.poseObservations = observations.toArray(new PoseObservation[0]);
    inputs.tagIds = TagIds.toArray(tagIds);
  }

  private double secondsSinceLastFrame() {
    return (NetworkTablesJNI.now() - latencySubscriber.getLastChange()) / MICROSECONDS_PER_SECOND;
  }

  /** Flushing right away is what Limelight recommends, so MegaTag2 uses the newest heading. */
  private void sendRobotYaw() {
    LimelightBotpose.fillOrientation(orientation, yawSource.robotYaw());
    orientationPublisher.set(orientation);
    networkTables.flush();
  }

  private void readBotposes(DoubleArraySubscriber subscriber, PoseObservationType type) {
    for (TimestampedDoubleArray sample : subscriber.readQueue()) {
      if (LimelightBotpose.hasPose(sample.value)) {
        observations.add(LimelightBotpose.toObservation(sample, type));
        LimelightBotpose.addTagIds(sample.value, tagIds);
      }
    }
  }
}
