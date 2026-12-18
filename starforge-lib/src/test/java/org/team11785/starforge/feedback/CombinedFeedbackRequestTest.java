package org.team11785.starforge.feedback;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CombinedFeedbackRequestTest {
  @Test
  void drivesEveryPart() {
    ManualClock clock = new ManualClock();
    PriorityRequest<TestState> leds = new PriorityRequest<>(new TestState("Led", 1), clock);
    PriorityRequest<TestState> rumble = new PriorityRequest<>(new TestState("Rumble", 1), clock);
    CombinedFeedbackRequest both = new CombinedFeedbackRequest(leds, rumble);

    both.setActive(true);
    assertTrue(leds.isActive() && rumble.isActive() && both.isActive());
    both.clear();
    assertFalse(leds.isActive() || rumble.isActive() || both.isActive());
  }
}
