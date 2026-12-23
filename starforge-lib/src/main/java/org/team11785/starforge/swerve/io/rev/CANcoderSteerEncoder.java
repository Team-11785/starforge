package org.team11785.starforge.swerve.io.rev;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.revrobotics.spark.SparkBase;
import org.team11785.starforge.hardware.phoenix.CANcoderConfigurationAttempt;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;
import org.team11785.starforge.hardware.phoenix.PhoenixSignals;
import org.team11785.starforge.hardware.rev.MotorEncoderReader;
import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkFeedbackReader;
import org.team11785.starforge.hardware.rev.SparkRetry;
import org.wpilib.math.util.UnitConversions;
import org.wpilib.units.measure.Angle;

/**
 * A CANcoder on the module (SDS and other non-MAXSwerve modules). A Spark cannot close its loop on
 * a CANcoder, so the steer Spark runs on its motor encoder in module radians, seeded once from the
 * CANcoder at boot. The CANcoder's signal joins the shared Phoenix refresh, so the robot must call
 * {@code PhoenixSignals.refreshAll()} every loop.
 */
public class CANcoderSteerEncoder implements SteerAbsoluteEncoder {
  private static final String ENCODER_KIND = "Steer CANcoder";
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final double BOOT_WAIT_SECONDS = 0.25;
  private static final double SIGNAL_HZ = 50.0;

  private final CANcoder cancoder;
  private final StatusSignal<Angle> absolutePosition;
  private double absoluteRadians = 0.0;
  private boolean connected = false;

  /**
   * @param offsetRotations the CANcoder magnet offset, added to the raw reading
   * @param clockwisePositive whether the CANcoder counts up turning clockwise, facing its LED
   */
  public CANcoderSteerEncoder(
      int canId,
      String busName,
      double offsetRotations,
      boolean clockwisePositive,
      PhoenixSignals signals) {
    cancoder = new CANcoder(canId, new CANBus(busName));
    PhoenixRetry.forDevice(ENCODER_KIND, canId, busName)
        .retry(
            APPLY_CONFIGURATION,
            new CANcoderConfigurationAttempt(
                cancoder, configuration(offsetRotations, clockwisePositive)));
    absolutePosition = cancoder.getAbsolutePosition();
    absolutePosition.setUpdateFrequency(SIGNAL_HZ);
    signals.register(busName, absolutePosition);
  }

  @Override
  public void configureSteer(SparkConfigTarget steerConfig) {}

  /** Seeds the motor encoder with the CANcoder's angle, waiting for one fresh reading. */
  @Override
  public SparkFeedbackReader steerFeedback(SparkBase steer, SparkRetry retry) {
    MotorEncoderReader reader = new MotorEncoderReader(steer.getEncoder(), retry);
    absolutePosition.waitForUpdate(BOOT_WAIT_SECONDS);
    reader.resetPosition(UnitConversions.rotationsToRadians(absolutePosition.getValueAsDouble()));
    return reader;
  }

  @Override
  public void sample() {
    absoluteRadians = UnitConversions.rotationsToRadians(absolutePosition.getValueAsDouble());
    connected = BaseStatusSignal.isAllGood(absolutePosition);
  }

  @Override
  public double absoluteRadians() {
    return absoluteRadians;
  }

  @Override
  public boolean connected() {
    return connected;
  }

  private static CANcoderConfiguration configuration(
      double offsetRotations, boolean clockwisePositive) {
    CANcoderConfiguration configuration = new CANcoderConfiguration();
    configuration.MagnetSensor.MagnetOffset = offsetRotations;
    configuration.MagnetSensor.SensorDirection =
        clockwisePositive
            ? SensorDirectionValue.Clockwise_Positive
            : SensorDirectionValue.CounterClockwise_Positive;
    return configuration;
  }
}
