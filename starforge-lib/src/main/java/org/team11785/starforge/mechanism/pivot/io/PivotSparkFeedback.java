package org.team11785.starforge.mechanism.pivot.io;

import org.team11785.starforge.hardware.rev.SparkConfigFactory;
import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkFeedbackSensor;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;

/**
 * Picks a pivot Spark's feedback from its {@link PivotEncoder}: the motor encoder (seeded with the
 * starting angle, or by an {@code ExternalPositionSeed}), or a through-bore on the data port. A
 * Spark cannot close its loop on a CANcoder.
 */
final class PivotSparkFeedback {
  private static final String CANCODER_TEXT =
      "A Spark cannot use a CANcoder as feedback: use PivotEncoder.sparkAbsolute or a rotor seed";

  private PivotSparkFeedback() {}

  static SparkFeedbackSensor attach(SparkConfigTarget target, PivotEncoder encoder) {
    return switch (encoder.type()) {
      case ROTOR, EXTERNAL_ABSOLUTE -> SparkFeedbackSensor.MOTOR_ENCODER;
      case SPARK_ABSOLUTE -> attachAbsolute(target, encoder);
      case FUSED_CANCODER, REMOTE_CANCODER -> throw new IllegalArgumentException(CANCODER_TEXT);
    };
  }

  private static SparkFeedbackSensor attachAbsolute(
      SparkConfigTarget target, PivotEncoder encoder) {
    SparkConfigFactory.absoluteFeedback(
        target,
        encoder.magnetOffsetRotations(),
        encoder.clockwisePositive(),
        encoder.sensorToMechanismRatio());
    return SparkFeedbackSensor.DATA_PORT_ABSOLUTE;
  }
}
