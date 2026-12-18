package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.Pigeon2Configuration;
import com.ctre.phoenix6.hardware.Pigeon2;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import java.util.Queue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.QueueDrain;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;

/**
 * The CTRE Pigeon 2. Its yaw rides the odometry thread, so every wheel sample has a gyro sample
 * taken at the same moment.
 */
public class GyroIOPigeon2 implements GyroIO {
  private static final double ZERO_YAW_DEGREES = 0.0;

  private final Pigeon2 pigeon;
  private final StatusSignal<Angle> yaw;
  private final StatusSignal<AngularVelocity> yawVelocity;
  private final Queue<Double> yawDegreesQueue;
  private final Queue<Double> yawTimestampQueue;

  public GyroIOPigeon2(
      int canId, CANBus canBus, Pigeon2Configuration configuration, PhoenixContext phoenix) {
    pigeon = new Pigeon2(canId, canBus);
    yaw = pigeon.getYaw();
    yawVelocity = pigeon.getAngularVelocityZWorld();
    pigeon.getConfigurator().apply(configuration);
    pigeon.getConfigurator().setYaw(ZERO_YAW_DEGREES);
    yaw.setUpdateFrequency(phoenix.odometryThread().odometryHz());
    yawVelocity.setUpdateFrequency(phoenix.settings().controlSignalHz());
    pigeon.optimizeBusUtilization();
    phoenix.signals().register(canBus.getName(), yaw, yawVelocity);
    yawTimestampQueue = phoenix.odometryThread().makeTimestampQueue();
    yawDegreesQueue = phoenix.odometryThread().registerSignal(yaw.clone());
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    inputs.connected = BaseStatusSignal.isAllGood(yaw, yawVelocity);
    inputs.yawPosition = Rotation2d.fromDegrees(yaw.getValueAsDouble());
    inputs.yawVelocityRadPerSec = Units.degreesToRadians(yawVelocity.getValueAsDouble());
    inputs.odometryYawTimestamps = QueueDrain.toDoubles(yawTimestampQueue);
    inputs.odometryYawPositions = QueueDrain.degreesToRotation2d(yawDegreesQueue);
  }
}
