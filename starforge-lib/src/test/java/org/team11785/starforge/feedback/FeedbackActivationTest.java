package org.team11785.starforge.feedback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FeedbackActivationTest {
  private static final double EPSILON = 1e-9;

  private ManualClock clock;
  private FeedbackActivation activation;

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    activation = new FeedbackActivation(clock);
  }

  @Test
  void startsInactive() {
    assertFalse(activation.isActive());
  }

  @Test
  void setActiveLastsUntilCleared() {
    activation.setActive(true);
    clock.advanceSeconds(100);
    assertTrue(activation.isActive());
    activation.setActive(false);
    assertFalse(activation.isActive());
  }

  @Test
  void activateForExpiresOnItsOwn() {
    activation.activateFor(1.0);
    clock.advanceSeconds(0.99);
    assertTrue(activation.isActive());
    clock.advanceSeconds(0.02);
    assertFalse(activation.isActive());
  }

  @Test
  void settingActiveEveryLoopKeepsTheOriginalStart() {
    activation.setActive(true);
    clock.advanceSeconds(0.5);
    activation.setActive(true);
    assertEquals(0.5, activation.secondsSinceStart(clock.nowMicroseconds()), EPSILON);
  }

  @Test
  void reactivatingAfterExpiryRestartsTheClock() {
    activation.activateFor(0.1);
    clock.advanceSeconds(1.0);
    activation.activateFor(0.1);
    assertEquals(0.0, activation.secondsSinceStart(clock.nowMicroseconds()), EPSILON);
  }
}
