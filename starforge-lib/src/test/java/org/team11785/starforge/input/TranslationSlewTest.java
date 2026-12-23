package org.team11785.starforge.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TranslationSlewTest {
  private static final double RATE_PER_SECOND = 3.0;
  private static final double LOOP_SECONDS = 0.02;
  private static final double STEP = RATE_PER_SECOND * LOOP_SECONDS;
  private static final double EPSILON = 1e-9;
  private static final int PLENTY_OF_LOOPS = 100;

  private final TranslationSlew slew = new TranslationSlew(RATE_PER_SECOND, LOOP_SECONDS);

  @Test
  void aDiagonalStartsOffInItsOwnDirection() {
    slew.moveToward(0.8, 0.2);
    assertEquals(STEP, Math.hypot(slew.forward(), slew.left()), EPSILON);
    assertEquals(4.0, slew.forward() / slew.left(), EPSILON);
  }

  @Test
  void itArrivesAndStays() {
    for (int i = 0; i < PLENTY_OF_LOOPS; i++) {
      slew.moveToward(-0.5, 0.5);
    }
    assertEquals(-0.5, slew.forward(), EPSILON);
    assertEquals(0.5, slew.left(), EPSILON);
  }

  @Test
  void resetStartsFromRest() {
    slew.moveToward(1.0, 0.0);
    slew.reset();
    assertEquals(0.0, slew.forward(), EPSILON);
  }
}
