package org.team11785.starforge.vision.limelight;

import java.util.Collection;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.TargetObservation;
import org.wpilib.drivers.vision.limelight.FiducialTarget;
import org.wpilib.drivers.vision.limelight.LimelightResults;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation2d;

/**
 * Turns one decoded Limelight frame into Starforge observations. The driver reports both MegaTag
 * poses with the field center as the origin, which is the 2027 field frame.
 */
public final class LimelightObservations {
  private static final double MILLISECONDS_PER_SECOND = 1e3;
  private static final double NO_AMBIGUITY = 0.0;
  private static final int SINGLE_TAG = 1;
  private static final TargetObservation NO_TARGET =
      new TargetObservation(Rotation2d.ZERO, Rotation2d.ZERO);

  private LimelightObservations() {}

  /** Adds the frame's MegaTag1 and MegaTag2 poses; a frame that saw no field tag adds nothing. */
  public static void addPoses(LimelightResults frame, Collection<PoseObservation> observations) {
    int tagCount = fieldedTagCount(frame);
    if (tagCount == 0) {
      return;
    }
    addPose(
        frame,
        frame.robotPoseMT1,
        megaTag1Ambiguity(frame, tagCount),
        tagCount,
        PoseObservationType.MEGATAG_1,
        observations);
    addPose(
        frame,
        frame.robotPoseMT2,
        NO_AMBIGUITY,
        tagCount,
        PoseObservationType.MEGATAG_2,
        observations);
  }

  /** Adds the id of every tag the frame saw that is on the field map. */
  public static void addTagIds(LimelightResults frame, Collection<Integer> ids) {
    for (FiducialTarget tag : frame.fiducialTargets) {
      if (tag.fielded) {
        ids.add(tag.fiducialId);
      }
    }
  }

  public static TargetObservation target(LimelightResults frame) {
    if (!frame.valid) {
      return NO_TARGET;
    }
    return new TargetObservation(
        Rotation2d.fromDegrees(frame.txDegrees), Rotation2d.fromDegrees(frame.tyDegrees));
  }

  /** The camera reports a zero pose when that algorithm found none. */
  private static void addPose(
      LimelightResults frame,
      Pose3d pose,
      double ambiguity,
      int tagCount,
      PoseObservationType type,
      Collection<PoseObservation> observations) {
    if (pose.equals(Pose3d.ZERO)) {
      return;
    }
    observations.add(
        new PoseObservation(
            captureTimestampSeconds(frame),
            pose,
            ambiguity,
            tagCount,
            frame.avgTagDistanceMeters,
            type));
  }

  /** When the image was taken: when it arrived, minus the camera's own latency. */
  private static double captureTimestampSeconds(LimelightResults frame) {
    double latencyMillis = frame.captureLatencyMillis + frame.targetingLatencyMillis;
    return frame.receiveTimestampSeconds - latencyMillis / MILLISECONDS_PER_SECOND;
  }

  private static int fieldedTagCount(LimelightResults frame) {
    int count = 0;
    for (FiducialTarget tag : frame.fiducialTargets) {
      if (tag.fielded) {
        count++;
      }
    }
    return count;
  }

  /** Several tags together are never ambiguous. */
  private static double megaTag1Ambiguity(LimelightResults frame, int tagCount) {
    if (tagCount > SINGLE_TAG) {
      return NO_AMBIGUITY;
    }
    for (FiducialTarget tag : frame.fiducialTargets) {
      if (tag.fielded) {
        return tag.ambiguity;
      }
    }
    return NO_AMBIGUITY;
  }
}
