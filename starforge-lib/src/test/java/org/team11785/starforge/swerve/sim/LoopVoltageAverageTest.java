package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LoopVoltageAverageTest {
  private static final double EPSILON = 1e-12;
  private static final double SUB_TICK_SECONDS = 0.001;
  private static final int SUB_TICKS_PER_LOOP = 20;

  private final LoopVoltageAverage average = new LoopVoltageAverage();

  @Test
  void steadyVoltageAveragesToItself() {
    addSubTicks(6.0, SUB_TICKS_PER_LOOP);

    assertEquals(6.0, average.takeLoopAverage(), EPSILON);
  }

  @Test
  void averageWeighsEachVoltageByItsTime() {
    average.add(12.0, 0.015);
    average.add(-4.0, 0.005);

    assertEquals(8.0, average.takeLoopAverage(), EPSILON);
  }

  @Test
  void lastSubTickAloneWouldMissTheLoop() {
    addSubTicks(10.0, SUB_TICKS_PER_LOOP - 1);
    average.add(-10.0, SUB_TICK_SECONDS);

    assertEquals(9.0, average.takeLoopAverage(), EPSILON);
  }

  @Test
  void eachLoopStartsFresh() {
    addSubTicks(10.0, SUB_TICKS_PER_LOOP);
    average.takeLoopAverage();
    addSubTicks(2.0, SUB_TICKS_PER_LOOP);

    assertEquals(2.0, average.takeLoopAverage(), EPSILON);
  }

  @Test
  void loopWithoutSamplesRepeatsThePreviousAverage() {
    addSubTicks(3.0, SUB_TICKS_PER_LOOP);
    average.takeLoopAverage();

    assertEquals(3.0, average.takeLoopAverage(), EPSILON);
  }

  @Test
  void nothingEverAddedIsZero() {
    assertEquals(0.0, average.takeLoopAverage(), EPSILON);
  }

  private void addSubTicks(double volts, int count) {
    for (int i = 0; i < count; i++) {
      average.add(volts, SUB_TICK_SECONDS);
    }
  }
}
