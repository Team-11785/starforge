package org.team11785.starforge.vision.limelight;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.networktables.TimestampedDoubleArray;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;

/**
 * Reads the {@code botpose_wpiblue} / {@code botpose_orb_wpiblue} arrays a Limelight publishes:
 * {@code [x, y, z, roll, pitch, yaw, latencyMs, tagCount, tagSpan, avgDistance, avgArea]}, then
 * seven values per tag {@code [id, txnc, tync, ta, distToCamera, distToRobot, ambiguity]}.
 */
public final class LimelightBotpose {
  private static final int X = 0;
  private static final int Y = 1;
  private static final int Z = 2;
  private static final int ROLL_DEGREES = 3;
  private static final int PITCH_DEGREES = 4;
  private static final int YAW_DEGREES = 5;
  private static final int LATENCY_MS = 6;
  private static final int TAG_COUNT = 7;
  private static final int AVERAGE_DISTANCE_METERS = 9;
  private static final int FIRST_TAG = 11;
  private static final int VALUES_PER_TAG = 7;
  private static final int TAG_AMBIGUITY_OFFSET = 6;
  private static final int ORIENTATION_YAW_DEGREES = 0;
  private static final int ORIENTATION_LENGTH = 6;
  private static final double MICROSECONDS_PER_SECOND = 1e6;
  private static final double MILLISECONDS_PER_SECOND = 1e3;

  private LimelightBotpose() {}

  public static boolean hasPose(double[] botpose) {
    return botpose.length >= FIRST_TAG;
  }

  /**
   * MegaTag2 only uses the yaw, so the rates, pitch and roll stay zero.
   *
   * @return {@code [yaw, yawRate, pitch, pitchRate, roll, rollRate]} in degrees
   */
  public static double[] orientation(Rotation2d robotYaw) {
    double[] orientation = new double[ORIENTATION_LENGTH];
    fillOrientation(orientation, robotYaw);
    return orientation;
  }

  /** Allocation-free form of {@link #orientation} for the robot loop: reuse one array. */
  public static void fillOrientation(double[] orientation, Rotation2d robotYaw) {
    orientation[ORIENTATION_YAW_DEGREES] = robotYaw.getDegrees();
  }

  /** The length of the array {@link #fillOrientation} writes into. */
  public static int orientationLength() {
    return ORIENTATION_LENGTH;
  }

  public static PoseObservation toObservation(
      TimestampedDoubleArray sample, PoseObservationType type) {
    double[] botpose = sample.value;
    return new PoseObservation(
        captureTimestampSeconds(sample),
        pose(botpose),
        ambiguity(botpose, type),
        (int) botpose[TAG_COUNT],
        botpose[AVERAGE_DISTANCE_METERS],
        type);
  }

  public static List<Integer> tagIds(double[] botpose) {
    List<Integer> ids = new ArrayList<>();
    addTagIds(botpose, ids);
    return ids;
  }

  /** Adds every tag id in the array to {@code ids}. */
  public static void addTagIds(double[] botpose, Collection<Integer> ids) {
    for (int i = FIRST_TAG; i < botpose.length; i += VALUES_PER_TAG) {
      ids.add((int) botpose[i]);
    }
  }

  /** When the image was taken: when it was published, minus the camera's own latency. */
  private static double captureTimestampSeconds(TimestampedDoubleArray sample) {
    return sample.timestamp / MICROSECONDS_PER_SECOND
        - sample.value[LATENCY_MS] / MILLISECONDS_PER_SECOND;
  }

  private static Pose3d pose(double[] botpose) {
    return new Pose3d(
        botpose[X],
        botpose[Y],
        botpose[Z],
        new Rotation3d(
            Units.degreesToRadians(botpose[ROLL_DEGREES]),
            Units.degreesToRadians(botpose[PITCH_DEGREES]),
            Units.degreesToRadians(botpose[YAW_DEGREES])));
  }

  /** MegaTag2 is never ambiguous; otherwise the first tag's ambiguity is the one that matters. */
  private static double ambiguity(double[] botpose, PoseObservationType type) {
    int firstTagAmbiguity = FIRST_TAG + TAG_AMBIGUITY_OFFSET;
    if (type == PoseObservationType.MEGATAG_2 || botpose.length <= firstTagAmbiguity) {
      return 0.0;
    }
    return botpose[firstTagAmbiguity];
  }
}
