package org.team11785.starforge.swerve.steer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SteerGainsTest {
  private static final double EPSILON = 1e-9;
  private static final double TWO_PI = 2.0 * Math.PI;

  private final SteerGains gains =
      SteerGains.fromPhoenixPerRotation(TWO_PI * 10.0, TWO_PI, 0.1, TWO_PI * 2.0, TWO_PI * 0.5);

  @Test
  void kpPerRotationBecomesPerRadian() {
    assertEquals(10.0, gains.kpVoltsPerRadian(), EPSILON);
  }

  @Test
  void kdPerRotationBecomesPerRadian() {
    assertEquals(1.0, gains.kdVoltSecondsPerRadian(), EPSILON);
  }

  @Test
  void ksStaysInVolts() {
    assertEquals(0.1, gains.ksVolts(), EPSILON);
  }

  @Test
  void kvPerRotationBecomesPerRadian() {
    assertEquals(2.0, gains.kvVoltSecondsPerRadian(), EPSILON);
  }

  @Test
  void kaPerRotationBecomesPerRadian() {
    assertEquals(0.5, gains.kaVoltSecondsSquaredPerRadian(), EPSILON);
  }

  @Test
  void tunerXDefaultsMatchTheirRadianValues() {
    SteerGains tunerDefaults = SteerGains.fromPhoenixPerRotation(100.0, 0.5, 0.1, 1.91, 0.0);
    assertEquals(15.915494309, tunerDefaults.kpVoltsPerRadian(), 1e-6);
    assertEquals(0.079577472, tunerDefaults.kdVoltSecondsPerRadian(), 1e-6);
  }
}
