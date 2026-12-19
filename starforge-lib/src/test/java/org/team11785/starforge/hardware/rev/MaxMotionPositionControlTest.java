package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MaxMotionPositionControlTest {
  private static final double EPSILON = 1e-12;
  private static final double GOAL = 1.2;

  private final RecordingSetpointSink sink = new RecordingSetpointSink();
  private final MaxMotionPositionControl control = new MaxMotionPositionControl(sink);

  @Test
  void aMoveIsOneMaxMotionRequestWithNoArbitraryFeedforward() {
    control.moveTo(GOAL, 0.0, 0.0, 0);

    assertEquals(1, sink.sendCount);
    assertEquals(SparkSetpointKind.MAXMOTION_POSITION, sink.lastKind);
    assertEquals(GOAL, sink.lastSetpoint, EPSILON);
    assertEquals(0.0, sink.lastArbitraryFeedforwardVolts, EPSILON);
  }

  @Test
  void theSameSlotIsNotSentAgainEachLoop() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    control.followLoop(0.3, 0);
    control.followLoop(0.4, 0);

    assertEquals(1, sink.sendCount);
  }

  @Test
  void aNewStageResendsTheGoalWithItsSlot() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    control.followLoop(0.7, 1);

    assertEquals(2, sink.sendCount);
    assertEquals(1, sink.lastSlot);
    assertEquals(GOAL, sink.lastSetpoint, EPSILON);
  }

  @Test
  void aHaltedMoveIsNotResent() {
    control.moveTo(GOAL, 0.0, 0.0, 0);
    control.halt();
    control.followLoop(0.7, 1);

    assertEquals(1, sink.sendCount);
  }
}
