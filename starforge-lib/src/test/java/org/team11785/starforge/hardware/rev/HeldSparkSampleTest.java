package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeldSparkSampleTest {
  private static final double EPSILON = 1e-12;

  private final ScriptedSparkReading reading = new ScriptedSparkReading();
  private final HeldSparkSample sample = new HeldSparkSample(reading);

  @Test
  void goodReadsPassThrough() {
    reading.value = 3.5;

    assertEquals(3.5, sample.getAsDouble(), EPSILON);
  }

  @Test
  void aFailedReadRepeatsTheLastGoodValue() {
    reading.value = 3.5;
    sample.getAsDouble();
    reading.value = 99.0;
    reading.ok = false;

    assertEquals(3.5, sample.getAsDouble(), EPSILON);
  }

  @Test
  void theNextGoodReadCatchesUp() {
    reading.value = 3.5;
    sample.getAsDouble();
    reading.ok = false;
    sample.getAsDouble();
    reading.ok = true;
    reading.value = 4.0;

    assertEquals(4.0, sample.getAsDouble(), EPSILON);
  }
}
