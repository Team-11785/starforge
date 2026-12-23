package org.team11785.starforge.swerve.io.navx;

import com.studica.frc.AHRS;
import com.studica.frc.AHRS.NavXComType;
import java.util.Queue;
import org.team11785.starforge.hardware.phoenix.PhoenixOdometryThread;
import org.team11785.starforge.hardware.phoenix.QueueDrain;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;

/**
 * A Studica NavX on the MXP SPI port. Its yaw grows clockwise, so every reading is negated. Its yaw
 * rides the odometry thread like a Pigeon 2's.
 */
public class GyroIONavX implements GyroIO {
  private final AHRS navX;
  private final Queue<Double> yawPositionQueue;
  private final Queue<Double> yawTimestampQueue;

  public GyroIONavX(PhoenixOdometryThread odometryThread) {
    navX = new AHRS(NavXComType.kMXP_SPI, (byte) odometryThread.odometryHz());
    yawTimestampQueue = odometryThread.makeTimestampQueue();
    yawPositionQueue = odometryThread.registerSignal(new NavXYaw(navX));
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    inputs.connected = navX.isConnected();
    inputs.yawPosition = Rotation2d.fromDegrees(-navX.getYaw());
    inputs.yawVelocityRadPerSec = UnitConversions.degreesToRadians(-navX.getRawGyroZ());
    inputs.odometryYawTimestamps = QueueDrain.toDoubles(yawTimestampQueue);
    inputs.odometryYawPositions = QueueDrain.clockwiseDegreesToRotation2d(yawPositionQueue);
  }
}
