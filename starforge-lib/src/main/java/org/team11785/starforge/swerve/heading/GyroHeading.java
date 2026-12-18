package org.team11785.starforge.swerve.heading;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Twist2d;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputsAutoLogged;

/**
 * Heading read from a gyro. Holds its last value while the gyro is disconnected. Each gyro logs
 * under its own key, so several can be logged and replayed side by side.
 */
public class GyroHeading implements HeadingSource {
  private static final String LOG_KEY_PREFIX = "Drive/Gyro/";

  private final GyroIO io;
  private final GyroIOInputsAutoLogged inputs = new GyroIOInputsAutoLogged();
  private final String logKey;
  private final Alert disconnectedAlert;
  private Rotation2d lastHeading = Rotation2d.kZero;

  /**
   * @param name the gyro's name, logged under {@code Drive/Gyro/<name>}
   */
  public GyroHeading(GyroIO io, String name) {
    this.io = io;
    logKey = LOG_KEY_PREFIX + name;
    disconnectedAlert = new Alert(name + " gyro disconnected.", AlertType.kError);
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(logKey, inputs);
    disconnectedAlert.set(!inputs.connected);
  }

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    if (inputs.connected) {
      lastHeading = sampleOrLatest(sampleIndex);
    }
    return lastHeading;
  }

  @Override
  public boolean isConnected() {
    return inputs.connected;
  }

  /** The gyro may have fewer samples than the wheels this loop; fall back to its newest value. */
  private Rotation2d sampleOrLatest(int sampleIndex) {
    Rotation2d[] samples = inputs.odometryYawPositions;
    if (samples.length == 0) {
      return inputs.yawPosition;
    }
    return samples[Math.min(sampleIndex, samples.length - 1)];
  }
}
