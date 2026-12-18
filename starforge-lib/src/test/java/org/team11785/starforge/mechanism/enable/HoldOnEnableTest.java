package org.team11785.starforge.mechanism.enable;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HoldOnEnableTest {
  private final FakeEnableState state = new FakeEnableState();
  private final HoldOnEnable hold = new HoldOnEnable(state);

  @Test
  void holdsOnceOnTheFirstEnabledLoop() {
    assertFalse(hold.shouldHold());
    state.setEnabled(true);
    assertTrue(hold.shouldHold());
    assertFalse(hold.shouldHold());
  }

  @Test
  void doesNotHoldWhenAnAutoAlreadyGaveAGoal() {
    state.setEnabled(true);
    hold.commanded();
    assertFalse(hold.shouldHold());
  }

  @Test
  void holdsAgainOnTheNextEnable() {
    state.setEnabled(true);
    hold.commanded();
    hold.shouldHold();
    state.setEnabled(false);
    assertFalse(hold.shouldHold());
    state.setEnabled(true);
    assertTrue(hold.shouldHold());
  }

  @Test
  void commandsWhileDisabledDoNotCount() {
    hold.commanded();
    state.setEnabled(true);
    assertTrue(hold.shouldHold());
  }
}
