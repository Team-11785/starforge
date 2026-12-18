package org.team11785.starforge.vision.pipeline;

import edu.wpi.first.math.geometry.Pose3d;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.team11785.starforge.vision.reject.RejectReason;

/**
 * What one camera's frames turned into this loop, kept for logging. Cleared and refilled every
 * loop; the lists keep their capacity so steady state allocates nothing here.
 */
public class CameraResults {
  private static final int STD_DEVS_PER_POSE = 3;
  private static final int INITIAL_POSE_CAPACITY = 8;

  private final List<Pose3d> accepted = new ArrayList<>();
  private final List<Pose3d> rejected = new ArrayList<>();
  private final List<RejectReason> rejectReasons = new ArrayList<>();
  private double[] stdDevs = new double[INITIAL_POSE_CAPACITY * STD_DEVS_PER_POSE];
  private int stdDevCount = 0;
  private final List<Pose3d> tagPoses = new ArrayList<>();

  public void clear() {
    accepted.clear();
    rejected.clear();
    rejectReasons.clear();
    stdDevCount = 0;
    tagPoses.clear();
  }

  public void addAccepted(Pose3d robotPose, double linearMeters, double angularRadians) {
    accepted.add(robotPose);
    ensureStdDevRoom();
    stdDevs[stdDevCount++] = linearMeters;
    stdDevs[stdDevCount++] = linearMeters;
    stdDevs[stdDevCount++] = angularRadians;
  }

  private void ensureStdDevRoom() {
    if (stdDevCount + STD_DEVS_PER_POSE > stdDevs.length) {
      stdDevs = Arrays.copyOf(stdDevs, stdDevs.length * 2);
    }
  }

  public void addRejected(Pose3d robotPose, RejectReason reason) {
    rejected.add(robotPose);
    rejectReasons.add(reason);
  }

  public void addTagPose(Pose3d tagPose) {
    tagPoses.add(tagPose);
  }

  public List<Pose3d> accepted() {
    return accepted;
  }

  public List<Pose3d> rejected() {
    return rejected;
  }

  public List<RejectReason> rejectReasons() {
    return rejectReasons;
  }

  public List<Pose3d> tagPoses() {
    return tagPoses;
  }

  /** {@code [x, y, heading]} per accepted pose, in the order of {@link #accepted()}. */
  public double[] stdDevsFlattened() {
    return Arrays.copyOf(stdDevs, stdDevCount);
  }
}
