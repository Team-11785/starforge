package org.team11785.starforge.swerve.odometry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import org.team11785.starforge.vision.trust.MeasurementStdDevs;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.geometry.Twist2d;
import org.wpilib.math.kinematics.SwerveDriveKinematics;
import org.wpilib.math.kinematics.SwerveModulePosition;

/** Drives one estimator through a scenario; the same seed gives every estimator the same data. */
class EstimatorTrial {
  static final double HALF_TRACK_METERS = 0.27;
  static final Translation2d[] MODULES = {
    new Translation2d(HALF_TRACK_METERS, HALF_TRACK_METERS),
    new Translation2d(HALF_TRACK_METERS, -HALF_TRACK_METERS),
    new Translation2d(-HALF_TRACK_METERS, HALF_TRACK_METERS),
    new Translation2d(-HALF_TRACK_METERS, -HALF_TRACK_METERS)
  };
  private static final double DURATION_SECONDS = 30.0;
  private static final double SAMPLE_SECONDS = 0.004;
  private static final int SAMPLES_PER_FRAME = 10;
  private static final double SETTLED_SECONDS = 1.0;
  private static final double WHEEL_SCALE = 1.015;
  private static final double GYRO_DRIFT_RADIANS_PER_SECOND = 0.0003;
  private static final double BAD_FRAME_METERS = 1.0;
  private static final double CAMERA_LINEAR_NOISE = 0.01;
  private static final double CAMERA_HEADING_NOISE = 0.02;
  private static final double ASSUMED_LINEAR_NOISE = 0.02;
  private static final double ASSUMED_HEADING_NOISE = 0.06;
  private static final double SHOVE_SECONDS = 0.2;
  private static final Twist2d SHOVE_PER_SECOND = new Twist2d(0.0, 1.0, 1.5);
  private static final double PATH_RADIANS_PER_SECOND = 0.8;
  private static final double SPIN_RADIANS_PER_SECOND = 1.5;

  private final DrivingScenario scenario;
  private final EstimatorUnderTest estimator;
  private final Random random;
  private final double[] wheelMeters = new double[MODULES.length];
  private final Rotation2d[] wheelAngles = new Rotation2d[MODULES.length];
  private final List<Queue<CameraFrame>> framesInFlight = new ArrayList<>();
  private Pose2d truth = Pose2d.ZERO;
  private double squaredMeters = 0.0;
  private double squaredRadians = 0.0;
  private int graded = 0;

  EstimatorTrial(DrivingScenario scenario, EstimatorUnderTest estimator, long seed) {
    this.scenario = scenario;
    this.estimator = estimator;
    this.random = new Random(seed);
    for (int i = 0; i < MODULES.length; i++) {
      wheelAngles[i] = Rotation2d.ZERO;
    }
    for (int i = 0; i < scenario.cameraLatenciesSeconds().length; i++) {
      framesInFlight.add(new ArrayDeque<>());
    }
  }

  static SwerveDriveKinematics kinematics() {
    return new SwerveDriveKinematics(MODULES);
  }

  static SwerveModulePosition[] start() {
    SwerveModulePosition[] positions = new SwerveModulePosition[MODULES.length];
    for (int i = 0; i < positions.length; i++) {
      positions[i] = new SwerveModulePosition();
    }
    return positions;
  }

  EstimatorError run() {
    int samples = (int) Math.round(DURATION_SECONDS / SAMPLE_SECONDS);
    for (int sample = 1; sample <= samples; sample++) {
      double seconds = sample * SAMPLE_SECONDS;
      move(seconds);
      estimator.sample(
          seconds,
          truth.getRotation().plus(new Rotation2d(GYRO_DRIFT_RADIANS_PER_SECOND * seconds)),
          wheelPositions());
      if (sample % SAMPLES_PER_FRAME == 0) {
        exposeCameras(seconds);
      }
      deliverFrames(seconds);
      grade(seconds);
    }
    return new EstimatorError(
        100.0 * Math.sqrt(squaredMeters / graded),
        Math.toDegrees(Math.sqrt(squaredRadians / graded)));
  }

  private void move(double seconds) {
    Twist2d driven = drivenTwist(seconds);
    turnWheels(driven);
    truth = truth.plus(driven.exp());
    if (seconds >= scenario.shovedAtSeconds()
        && seconds < scenario.shovedAtSeconds() + SHOVE_SECONDS) {
      truth =
          truth.plus(
              new Twist2d(
                      0.0,
                      SHOVE_PER_SECOND.dy * SAMPLE_SECONDS,
                      SHOVE_PER_SECOND.dtheta * SAMPLE_SECONDS)
                  .exp());
    }
  }

  private Twist2d drivenTwist(double seconds) {
    double phase = PATH_RADIANS_PER_SECOND * seconds;
    double speed = scenario.speedMetersPerSecond() * SAMPLE_SECONDS;
    double turn = scenario.spins() ? SPIN_RADIANS_PER_SECOND * Math.sin(phase / 2.0) : 0.0;
    return new Twist2d(
        speed * Math.cos(phase), speed * Math.sin(2.0 * phase), turn * SAMPLE_SECONDS);
  }

  private void turnWheels(Twist2d driven) {
    for (int i = 0; i < MODULES.length; i++) {
      double dx = driven.dx - driven.dtheta * MODULES[i].getY();
      double dy = driven.dy + driven.dtheta * MODULES[i].getX();
      double distance = Math.hypot(dx, dy);
      wheelMeters[i] += distance * WHEEL_SCALE;
      if (distance > 0.0) {
        wheelAngles[i] = new Rotation2d(Math.atan2(dy, dx));
      }
    }
  }

  private SwerveModulePosition[] wheelPositions() {
    SwerveModulePosition[] positions = new SwerveModulePosition[MODULES.length];
    for (int i = 0; i < positions.length; i++) {
      positions[i] = new SwerveModulePosition(wheelMeters[i], wheelAngles[i]);
    }
    return positions;
  }

  private void exposeCameras(double seconds) {
    for (Queue<CameraFrame> frames : framesInFlight) {
      frames.add(new CameraFrame(noisyPose(), seconds));
    }
  }

  private Pose2d noisyPose() {
    double scale = scenario.tagDistanceMeters() * scenario.tagDistanceMeters();
    double badFrame = random.nextDouble() < scenario.badFrameChance() ? BAD_FRAME_METERS : 0.0;
    return new Pose2d(
        truth.getX() + random.nextGaussian() * CAMERA_LINEAR_NOISE * scale + badFrame,
        truth.getY() + random.nextGaussian() * CAMERA_LINEAR_NOISE * scale,
        truth
            .getRotation()
            .plus(new Rotation2d(random.nextGaussian() * CAMERA_HEADING_NOISE * scale)));
  }

  private void deliverFrames(double seconds) {
    double scale = scenario.tagDistanceMeters() * scenario.tagDistanceMeters();
    MeasurementStdDevs stdDevs =
        new MeasurementStdDevs(ASSUMED_LINEAR_NOISE * scale, ASSUMED_HEADING_NOISE * scale);
    for (int i = 0; i < framesInFlight.size(); i++) {
      Queue<CameraFrame> frames = framesInFlight.get(i);
      while (!frames.isEmpty()
          && frames.peek().takenAtSeconds() + scenario.cameraLatenciesSeconds()[i] <= seconds) {
        CameraFrame frame = frames.remove();
        estimator.vision(frame.pose(), frame.takenAtSeconds(), stdDevs.toMatrix());
      }
    }
  }

  private void grade(double seconds) {
    if (seconds < SETTLED_SECONDS) {
      return;
    }
    Transform2d error = estimator.pose().minus(truth);
    squaredMeters += error.getTranslation().getSquaredNorm();
    squaredRadians += error.getRotation().getRadians() * error.getRotation().getRadians();
    graded++;
  }
}
