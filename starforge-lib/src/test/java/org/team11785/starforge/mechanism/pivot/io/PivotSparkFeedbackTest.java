package org.team11785.starforge.mechanism.pivot.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.hardware.rev.SparkFeedbackSensor;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;

class PivotSparkFeedbackTest {
  private static final int CANCODER_ID = 4;

  @Test
  void rotorAndRoborioEncodersCloseTheLoopOnTheMotorEncoder() {
    assertEquals(
        SparkFeedbackSensor.MOTOR_ENCODER,
        PivotSparkFeedback.attach(new UnusedSparkConfigTarget(), PivotEncoder.rotor()));
    assertEquals(
        SparkFeedbackSensor.MOTOR_ENCODER,
        PivotSparkFeedback.attach(new UnusedSparkConfigTarget(), PivotEncoder.externalAbsolute()));
  }

  @Test
  void aDataPortThroughBoreBecomesTheFeedback() {
    assertEquals(
        SparkFeedbackSensor.DATA_PORT_ABSOLUTE,
        PivotSparkFeedback.attach(
            new UnusedSparkConfigTarget(), PivotEncoder.sparkAbsolute(0.1, false)));
  }

  @Test
  void aCancoderIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        new SparkFeedbackAttaching(PivotEncoder.remoteCANcoder(CANCODER_ID, 0.0, false)));
  }
}
