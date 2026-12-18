package org.team11785.starforge.swerve.io.t265;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.IntegerSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.NetworkTablesJNI;
import org.team11785.starforge.heading.T265Trust;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;

/**
 * The Intel T265 tracking camera used as a gyro. The t265-bridge program on the roboRIO publishes
 * the camera's pose to NetworkTables, and this reads its yaw (counter-clockwise positive, zeroed
 * where the camera was when the bridge started).
 */
public class GyroIOT265 implements GyroIO {
  private static final String POSE_TOPIC = "/T265/pose";
  private static final String CONFIDENCE_TOPIC = "/T265/confidence";
  private static final int YAW_DEGREES_INDEX = 2;
  private static final double MICROSECONDS_PER_SECOND = 1e6;
  private static final long NO_CONFIDENCE = 0;

  private final DoubleArraySubscriber pose;
  private final IntegerSubscriber confidence;

  public GyroIOT265(NetworkTableInstance networkTables) {
    pose = networkTables.getDoubleArrayTopic(POSE_TOPIC).subscribe(new double[] {});
    confidence = networkTables.getIntegerTopic(CONFIDENCE_TOPIC).subscribe(NO_CONFIDENCE);
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    double[] latestPose = pose.get();
    inputs.connected =
        latestPose.length > YAW_DEGREES_INDEX
            && T265Trust.isTrusted(secondsSinceLastPose(), confidence.get());
    if (inputs.connected) {
      inputs.yawPosition = Rotation2d.fromDegrees(latestPose[YAW_DEGREES_INDEX]);
    }
  }

  private double secondsSinceLastPose() {
    return (NetworkTablesJNI.now() - pose.getLastChange()) / MICROSECONDS_PER_SECOND;
  }
}
