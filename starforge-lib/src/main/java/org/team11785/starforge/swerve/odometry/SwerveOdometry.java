package org.team11785.starforge.swerve.odometry;

import java.util.Optional;
import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.vision.VisionMeasurementSink;
import org.team11785.starforge.vision.trust.MeasurementStdDevs;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.geometry.Twist2d;
import org.wpilib.math.interpolation.TimeInterpolatableBuffer;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveDriveOdometry;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/**
 * Tracks where the robot is on the field from wheel samples, a heading source and vision. Vision
 * poses are weighed by {@link PoseUncertainty} and applied at the moment the camera took them.
 * Plain math with no hardware, so it can be unit tested.
 */
public class SwerveOdometry implements VisionMeasurementSink {
  private static final double HISTORY_SECONDS = 1.5;
  private static final int LINEAR_ROW = 0;
  private static final int ANGULAR_ROW = 2;
  private static final int COLUMN = 0;

  private final SwerveDriveKinematics kinematics;
  private final HeadingSource headingSource;
  private final PoseUncertainty uncertainty = new PoseUncertainty(WheelDrift.TYPICAL);
  private final SwerveDriveOdometry odometry;
  private final TimeInterpolatableBuffer<Pose2d> odometryHistory =
      TimeInterpolatableBuffer.createBuffer(HISTORY_SECONDS);
  private final double driveRadiusMeters;

  private SwerveModulePosition[] lastPositions;
  private Rotation2d rawHeading = Rotation2d.ZERO;
  private double lastTimestampSeconds = Double.NaN;
  private PoseCorrection correction = PoseCorrection.NONE;
  private Pose2d pose = Pose2d.ZERO;

  public SwerveOdometry(SwerveDriveKinematics kinematics, HeadingSource headingSource) {
    this.kinematics = kinematics;
    this.headingSource = headingSource;
    this.lastPositions = zeroPositions(kinematics.getModules().length);
    this.odometry = new SwerveDriveOdometry(kinematics, rawHeading, lastPositions, Pose2d.ZERO);
    this.driveRadiusMeters = farthestModuleMeters(kinematics.getModules());
  }

  /** Adds one odometry sample: every module's position at the same moment. */
  public void addSample(
      double timestampSeconds, int sampleIndex, SwerveModulePosition[] positions) {
    Twist2d wheelTwist = kinematics.toTwist2d(lastPositions, positions);
    lastPositions = positions;
    Rotation2d lastHeading = rawHeading;
    rawHeading = headingSource.headingAt(sampleIndex, wheelTwist);
    trackDrift(timestampSeconds, wheelTwist, rawHeading.minus(lastHeading).getRadians());
    odometryHistory.addSample(timestampSeconds, odometry.update(rawHeading, positions));
    pose = correction.apply(odometry.getPose());
  }

  public Pose2d getPose() {
    return pose;
  }

  /** The heading source alone, untouched by vision and pose resets. */
  public Rotation2d getRawHeading() {
    return rawHeading;
  }

  /** How far off {@link #getPose} might be (one standard deviation). */
  public MeasurementStdDevs getPoseStdDevs() {
    return uncertainty.standardDeviations();
  }

  /** Moves the robot to a new pose. Re-zeroing the heading is a reset with a new rotation. */
  public void resetPose(Pose2d newPose, SwerveModulePosition[] positions) {
    lastPositions = positions;
    odometry.resetPosition(rawHeading, positions, newPose);
    odometryHistory.clear();
    correction = PoseCorrection.NONE;
    pose = newPose;
    uncertainty.poseWasSet();
  }

  /** A frame from before the last reset, or older than the history, is dropped. */
  @Override
  public void addVisionMeasurement(
      Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> standardDeviations) {
    if (odometryHistory.getInternalBuffer().isEmpty()
        || timestampSeconds < odometryHistory.getInternalBuffer().firstKey()) {
      return;
    }
    Optional<Pose2d> odometryThen = odometryHistory.getSample(timestampSeconds);
    if (odometryThen.isPresent()) {
      fuse(
          visionPose,
          odometryThen.get(),
          standardDeviations.get(LINEAR_ROW, COLUMN),
          standardDeviations.get(ANGULAR_ROW, COLUMN));
    }
  }

  private void fuse(
      Pose2d visionPose, Pose2d odometryThen, double linearStdDev, double angularStdDev) {
    Pose2d poseThen = correction.apply(odometryThen);
    Translation2d error = visionPose.getTranslation().minus(poseThen.getTranslation());
    double errorRadians = visionPose.getRotation().minus(poseThen.getRotation()).getRadians();
    if (!uncertainty.believes(error.getNorm(), errorRadians, linearStdDev, angularStdDev)) {
      return;
    }
    Pose2d corrected =
        new Pose2d(
            poseThen.getTranslation().plus(error.times(uncertainty.fusePosition(linearStdDev))),
            poseThen
                .getRotation()
                .plus(new Rotation2d(errorRadians * uncertainty.fuseHeading(angularStdDev))));
    correction = new PoseCorrection(corrected, odometryThen);
    pose = correction.apply(odometry.getPose());
  }

  /** The first sample only sets the starting point: a gyro may boot at any heading. */
  private void trackDrift(double timestampSeconds, Twist2d wheelTwist, double turnedRadians) {
    if (!Double.isNaN(lastTimestampSeconds)) {
      uncertainty.moved(
          new OdometryStep(
              timestampSeconds - lastTimestampSeconds,
              Math.hypot(wheelTwist.dx, wheelTwist.dy),
              turnedRadians,
              Math.abs(wheelTwist.dtheta - turnedRadians) * driveRadiusMeters),
          headingSource.drift());
    }
    lastTimestampSeconds = timestampSeconds;
  }

  private static double farthestModuleMeters(Translation2d[] modules) {
    double farthest = 0.0;
    for (Translation2d module : modules) {
      farthest = Math.max(farthest, module.getNorm());
    }
    return farthest;
  }

  private static SwerveModulePosition[] zeroPositions(int moduleCount) {
    SwerveModulePosition[] positions = new SwerveModulePosition[moduleCount];
    for (int i = 0; i < moduleCount; i++) {
      positions[i] = new SwerveModulePosition();
    }
    return positions;
  }
}
