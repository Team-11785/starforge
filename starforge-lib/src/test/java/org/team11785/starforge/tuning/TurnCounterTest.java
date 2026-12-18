package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TurnCounterTest {
  private static final double STEP_DEGREES = 30.0;
  private static final int STEPS_PER_TURN = 12;
  private static final int TURNS = 10;
  private static final double EPSILON = 1e-9;

  @Test
  void countsManyFullTurnsAcrossTheWrap() {
    TurnCounter counter = new TurnCounter();
    counter.reset(0.0);
    for (int step = 1; step <= TURNS * STEPS_PER_TURN; step++) {
      counter.update(wrapToHalfTurn(step * STEP_DEGREES));
    }
    assertEquals(3600.0, counter.totalDegrees(), EPSILON);
  }

  @Test
  void clockwiseTurnsCountNegative() {
    TurnCounter counter = new TurnCounter();
    counter.reset(-170.0);
    counter.update(170.0);
    assertEquals(-20.0, counter.totalDegrees(), EPSILON);
  }

  @Test
  void resetStartsFromZero() {
    TurnCounter counter = new TurnCounter();
    counter.reset(0.0);
    counter.update(90.0);
    counter.reset(90.0);
    assertEquals(0.0, counter.totalDegrees(), EPSILON);
  }

  private static double wrapToHalfTurn(double degrees) {
    return Math.IEEEremainder(degrees, 360.0);
  }
}
