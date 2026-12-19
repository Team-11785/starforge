package org.team11785.starforge.mechanism.pivot.io;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import org.team11785.starforge.hardware.phoenix.CANcoderConfigurationAttempt;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;

/**
 * Points a pivot's Talon FX at a CANcoder on the arm shaft, so the Talon knows the absolute angle
 * at boot. The Talon then counts CANcoder rotations as mechanism rotations and uses the gearbox
 * between the rotor and the CANcoder for fusing.
 */
final class PivotCANcoderFeedback {
  private static final String ENCODER_KIND = "Pivot CANcoder";
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final String SPARK_ENCODER_TEXT =
      "A Talon FX cannot read an encoder on a Spark data port: use PivotIOSpark";

  private PivotCANcoderFeedback() {}

  static void attach(TalonFXConfiguration configuration, PivotConfig config) {
    PivotEncoder encoder = config.encoder();
    FeedbackSensorSourceValue source = sensorSource(encoder);
    String busName = config.motors().ids().busName();
    CANcoder cancoder = new CANcoder(encoder.canId(), new CANBus(busName));
    PhoenixRetry.forDevice(ENCODER_KIND, encoder.canId(), busName)
        .retry(
            APPLY_CONFIGURATION,
            new CANcoderConfigurationAttempt(cancoder, cancoderConfiguration(encoder)));
    configuration.Feedback.FeedbackRemoteSensorID = encoder.canId();
    configuration.Feedback.FeedbackSensorSource = source;
    configuration.Feedback.SensorToMechanismRatio = encoder.sensorToMechanismRatio();
    configuration.Feedback.RotorToSensorRatio =
        config.motors().gearbox().reduction() / encoder.sensorToMechanismRatio();
  }

  private static CANcoderConfiguration cancoderConfiguration(PivotEncoder encoder) {
    CANcoderConfiguration configuration = new CANcoderConfiguration();
    configuration.MagnetSensor.MagnetOffset = encoder.magnetOffsetRotations();
    configuration.MagnetSensor.SensorDirection =
        encoder.clockwisePositive()
            ? SensorDirectionValue.Clockwise_Positive
            : SensorDirectionValue.CounterClockwise_Positive;
    return configuration;
  }

  private static FeedbackSensorSourceValue sensorSource(PivotEncoder encoder) {
    return switch (encoder.type()) {
      case FUSED_CANCODER -> FeedbackSensorSourceValue.FusedCANcoder;
      case REMOTE_CANCODER -> FeedbackSensorSourceValue.RemoteCANcoder;
      case ROTOR, EXTERNAL_ABSOLUTE -> FeedbackSensorSourceValue.RotorSensor;
      case SPARK_ABSOLUTE -> throw new IllegalArgumentException(SPARK_ENCODER_TEXT);
    };
  }
}
