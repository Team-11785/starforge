package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SoftLimitBypassTest {
  private final RecordingSoftLimitSwitch limitSwitch = new RecordingSoftLimitSwitch();

  @Test
  void homingTurnsTheLimitsOffOnceAndTheNextRequestBackOn() {
    SoftLimitBypass bypass = new SoftLimitBypass(limitSwitch, true);

    bypass.bypass();
    bypass.bypass();
    bypass.restore();
    bypass.restore();

    assertEquals(2, limitSwitch.changes);
    assertTrue(limitSwitch.enabled);
  }

  @Test
  void ordinaryRequestsSendNothing() {
    SoftLimitBypass bypass = new SoftLimitBypass(limitSwitch, true);

    bypass.restore();

    assertEquals(0, limitSwitch.changes);
  }

  @Test
  void withoutConfiguredLimitsNothingIsEverSent() {
    SoftLimitBypass bypass = new SoftLimitBypass(limitSwitch, false);

    bypass.bypass();
    bypass.restore();

    assertEquals(0, limitSwitch.changes);
  }
}
