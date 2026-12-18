package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.steer.SteerExpoLimits;

class WrappedExponentialSetpointTest {
  private static final double MAX_VOLTS = 12.0;
  private static final double SUB_TICK_SECONDS = 0.001;
  private static final int STEPS_TO_SETTLE = 3000;
  private static final double POSITION_TOLERANCE_RADIANS = 1e-3;

  private final SteerExpoLimits limits = SteerExpoLimits.fromPhoenixPerRotation(1.85, 0.1);
  private final WrappedExponentialSetpoint setpoint =
      new WrappedExponentialSetpoint(limits, MAX_VOLTS);

  @Test
  void reachesTheGoal() {
    setpoint.reset(0.0, 0.0);
    advance(1.0);
    assertEquals(1.0, setpoint.positionRadians(), POSITION_TOLERANCE_RADIANS);
  }

  @Test
  void velocityStaysBelowTheKvLimit() {
    setpoint.reset(0.0, 0.0);
    double maxSeen = 0.0;
    for (int i = 0; i < STEPS_TO_SETTLE; i++) {
      setpoint.advance(3.0, SUB_TICK_SECONDS);
      maxSeen = Math.max(maxSeen, Math.abs(setpoint.velocityRadPerSec()));
    }
    assertTrue(maxSeen <= MAX_VOLTS / limits.kvVoltSecondsPerRadian() + 1e-9);
  }

  @Test
  void takesTheShortWayAcrossTheWrap() {
    setpoint.reset(3.0, 0.0);
    advance(-3.0);
    assertTrue(setpoint.positionRadians() > 3.0);
  }

  private void advance(double goalRadians) {
    for (int i = 0; i < STEPS_TO_SETTLE; i++) {
      setpoint.advance(goalRadians, SUB_TICK_SECONDS);
    }
  }
}
