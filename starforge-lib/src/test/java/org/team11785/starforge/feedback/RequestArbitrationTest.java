package org.team11785.starforge.feedback;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RequestArbitrationTest {
  private ManualClock clock;
  private PriorityRequest<TestState> low;
  private PriorityRequest<TestState> high;
  private PriorityRequest<TestState> otherHigh;
  private List<PriorityRequest<TestState>> requests;

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    low = new PriorityRequest<>(new TestState("Low", 1), clock);
    high = new PriorityRequest<>(new TestState("High", 5), clock);
    otherHigh = new PriorityRequest<>(new TestState("OtherHigh", 5), clock);
    requests = List.of(low, high, otherHigh);
  }

  @Test
  void noActiveRequestPicksNothing() {
    assertNull(RequestArbitration.pickActive(requests, clock.nowMicroseconds()));
  }

  @Test
  void highestActivePriorityWins() {
    low.setActive(true);
    high.setActive(true);
    assertSame(high, RequestArbitration.pickActive(requests, clock.nowMicroseconds()));
  }

  @Test
  void equalPrioritiesGoToTheLaterActivation() {
    otherHigh.setActive(true);
    clock.advanceSeconds(0.1);
    high.setActive(true);
    assertSame(high, RequestArbitration.pickActive(requests, clock.nowMicroseconds()));
  }

  @Test
  void anExpiredRequestStopsWinning() {
    low.setActive(true);
    high.activateFor(0.5);
    clock.advanceSeconds(0.6);
    assertSame(low, RequestArbitration.pickActive(requests, clock.nowMicroseconds()));
  }
}
