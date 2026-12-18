package org.team11785.starforge.sensor.encoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DutyCycleHealthTest {
  private static final int THROUGH_BORE_HZ = 975;
  private static final int NO_PULSES_HZ = 0;
  private static final int NOISE_HZ = 20;

  @Test
  void pulsesAtTheEncoderRateAreConnected() {
    assertTrue(DutyCycleHealth.connected(true, THROUGH_BORE_HZ));
  }

  @Test
  void noPulsesIsDisconnectedEvenIfWpilibDisagrees() {
    assertFalse(DutyCycleHealth.connected(true, NO_PULSES_HZ));
    assertFalse(DutyCycleHealth.connected(true, NOISE_HZ));
  }

  @Test
  void wpilibDisconnectedIsDisconnected() {
    assertFalse(DutyCycleHealth.connected(false, THROUGH_BORE_HZ));
  }
}
