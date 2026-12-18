package org.team11785.starforge.mechanism.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SoftLimitsTest {
  private static final double MINIMUM = 0.0;
  private static final double MAXIMUM = 1.83;
  private static final double INSIDE = 1.0;
  private static final double ABOVE = 2.5;
  private static final double BELOW = -0.4;
  private static final double UP_VOLTS = 4.0;
  private static final double DOWN_VOLTS = -4.0;

  private final SoftLimits limits = new SoftLimits(MINIMUM, MAXIMUM);

  @Test
  void goalsAreClampedIntoRange() {
    assertEquals(INSIDE, limits.clamp(INSIDE));
    assertEquals(MAXIMUM, limits.clamp(ABOVE));
    assertEquals(MINIMUM, limits.clamp(BELOW));
  }

  @Test
  void voltagePushingPastALimitIsCut() {
    assertEquals(0.0, limits.limitVolts(UP_VOLTS, MAXIMUM));
    assertEquals(0.0, limits.limitVolts(DOWN_VOLTS, MINIMUM));
  }

  @Test
  void voltageBackIntoRangeIsKept() {
    assertEquals(DOWN_VOLTS, limits.limitVolts(DOWN_VOLTS, MAXIMUM));
    assertEquals(UP_VOLTS, limits.limitVolts(UP_VOLTS, MINIMUM));
    assertEquals(UP_VOLTS, limits.limitVolts(UP_VOLTS, INSIDE));
  }

  @Test
  void unlimitedNeverClampsAndIsNotBounded() {
    assertEquals(ABOVE, SoftLimits.UNLIMITED.clamp(ABOVE));
    assertFalse(SoftLimits.UNLIMITED.isBounded());
    assertTrue(limits.isBounded());
  }
}
