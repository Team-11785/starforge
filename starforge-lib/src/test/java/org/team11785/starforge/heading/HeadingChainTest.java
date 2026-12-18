package org.team11785.starforge.heading;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import edu.wpi.first.math.geometry.Twist2d;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeadingChainTest {
  private static final double PRIMARY_DEGREES_PER_SAMPLE = 1.0;
  private static final double SECONDARY_DEGREES_PER_SAMPLE = 2.0;
  private static final double LAST_RESORT_DEGREES_PER_SAMPLE = 4.0;
  private static final double EPSILON_DEGREES = 1e-9;
  private static final Twist2d NO_WHEEL_MOTION = new Twist2d();

  private TurningFakeHeading primary;
  private TurningFakeHeading secondary;
  private TurningFakeHeading lastResort;
  private HeadingSource chain;

  @BeforeEach
  void setUp() {
    primary = new TurningFakeHeading(PRIMARY_DEGREES_PER_SAMPLE);
    secondary = new TurningFakeHeading(SECONDARY_DEGREES_PER_SAMPLE);
    lastResort = new TurningFakeHeading(LAST_RESORT_DEGREES_PER_SAMPLE);
    chain = HeadingChain.of(List.of(primary, secondary), lastResort);
  }

  @Test
  void noGyrosLeavesOnlyTheLastResort() {
    assertSame(lastResort, HeadingChain.of(List.of(), lastResort));
  }

  @Test
  void firstSourceIsUsedWhileConnected() {
    assertEquals(PRIMARY_DEGREES_PER_SAMPLE, turnOverOneSample(), EPSILON_DEGREES);
  }

  @Test
  void secondSourceTakesOverWhenFirstDisconnects() {
    primary.setConnected(false);
    assertEquals(SECONDARY_DEGREES_PER_SAMPLE, turnOverOneSample(), EPSILON_DEGREES);
  }

  @Test
  void lastResortTakesOverWhenEveryGyroDisconnects() {
    primary.setConnected(false);
    secondary.setConnected(false);
    assertEquals(LAST_RESORT_DEGREES_PER_SAMPLE, turnOverOneSample(), EPSILON_DEGREES);
  }

  @Test
  void firstSourceIsUsedAgainOnceItReconnects() {
    primary.setConnected(false);
    turnOverOneSample();
    primary.setConnected(true);
    assertEquals(PRIMARY_DEGREES_PER_SAMPLE, turnOverOneSample(), EPSILON_DEGREES);
  }

  @Test
  void periodicReachesEverySource() {
    chain.periodic();
    assertEquals(1, primary.periodicCalls());
    assertEquals(1, secondary.periodicCalls());
    assertEquals(1, lastResort.periodicCalls());
  }

  /** Two samples, because a source switch re-seeds on the first so the heading doesn't jump. */
  private double turnOverOneSample() {
    double before = chain.headingAt(0, NO_WHEEL_MOTION).getDegrees();
    double after = chain.headingAt(1, NO_WHEEL_MOTION).getDegrees();
    return after - before;
  }
}
