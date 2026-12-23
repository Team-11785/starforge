package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.hardware.traits.CommonPigeon;
import java.util.Queue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.QueueDrain;
import org.team11785.starforge.swerve.io.GyroIOInputs;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;

/**
 * Reads any Pigeon's yaw. It rides the odometry thread, so every wheel sample has a gyro sample
 * taken at the same moment.
 */
class PigeonYawReader {
  /** The drive starts its pose estimator at this yaw, so the Pigeon must boot at it too. */
  static final double BOOT_YAW_DEGREES = 0.0;

  private final StatusSignal<Angle> yaw;
  private final StatusSignal<AngularVelocity> yawVelocity;
  private final Queue<Double> yawDegreesQueue;
  private final Queue<Double> yawTimestampQueue;

  PigeonYawReader(CommonPigeon pigeon, String busName, PhoenixContext phoenix) {
    yaw = pigeon.getYaw();
    yawVelocity = pigeon.getAngularVelocityZWorld();
    yaw.setUpdateFrequency(phoenix.odometryThread().odometryHz());
    yawVelocity.setUpdateFrequency(phoenix.settings().controlSignalHz());
    phoenix.signals().register(busName, yaw, yawVelocity);
    yawTimestampQueue = phoenix.odometryThread().makeTimestampQueue();
    yawDegreesQueue = phoenix.odometryThread().registerSignal(yaw.clone());
  }

  void updateInputs(GyroIOInputs inputs) {
    inputs.connected = BaseStatusSignal.isAllGood(yaw, yawVelocity);
    inputs.yawPosition = Rotation2d.fromDegrees(yaw.getValueAsDouble());
    inputs.yawVelocityRadPerSec = UnitConversions.degreesToRadians(yawVelocity.getValueAsDouble());
    inputs.odometryYawTimestamps = QueueDrain.toDoubles(yawTimestampQueue);
    inputs.odometryYawPositions = QueueDrain.degreesToRotation2d(yawDegreesQueue);
  }
}
