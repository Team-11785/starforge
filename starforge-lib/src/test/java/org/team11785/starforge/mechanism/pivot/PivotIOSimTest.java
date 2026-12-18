package org.team11785.starforge.mechanism.pivot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;

class PivotIOSimTest {
  private static final double HORIZONTAL = 0.0;
  private static final double HALF_WAY_DOWN = Math.toRadians(-45.0);
  private static final double TOLERANCE_RADIANS = Math.toRadians(1.0);
  private static final int LOOPS_PER_SECOND = 50;
  private static final int MOVE_LOOPS = LOOPS_PER_SECOND;
  private static final int HOLD_LOOPS = 2 * LOOPS_PER_SECOND;
  private static final double FULL_VOLTS = 12.0;
  private static final double MAX_OVERRUN_RADIANS = Math.toRadians(3.0);

  private final PivotIOInputs inputs = new PivotIOInputs();

  @Test
  void trapezoidMoveReachesHorizontalFromTheHardStop() {
    PivotIOSim io = trapezoidPivot();
    io.runToAngle(HORIZONTAL);
    run(io, MOVE_LOOPS);

    assertEquals(HORIZONTAL, inputs.positionRadians, TOLERANCE_RADIANS);
  }

  @Test
  void exponentialMoveReachesHorizontal() {
    PivotIOSim io =
        new PivotIOSim(MantaLikeConfigs.pivot(ProfileShape.EXPONENTIAL), SimEnvironment.nominal());
    io.runToAngle(HORIZONTAL);
    run(io, MOVE_LOOPS);

    assertEquals(HORIZONTAL, inputs.positionRadians, TOLERANCE_RADIANS);
  }

  @Test
  void holdsAnAngleAgainstGravity() {
    PivotIOSim io = trapezoidPivot();
    io.runToAngle(HALF_WAY_DOWN);
    run(io, HOLD_LOOPS);

    assertEquals(HALF_WAY_DOWN, inputs.positionRadians, TOLERANCE_RADIANS);
  }

  @Test
  void softLimitStopsFullVoltageAtTheTop() {
    PivotIOSim io = trapezoidPivot();
    io.runVoltage(FULL_VOLTS);
    run(io, HOLD_LOOPS);

    PivotConfig config = MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID);
    assertTrue(inputs.positionRadians <= config.travel().maximum() + MAX_OVERRUN_RADIANS);
  }

  private static PivotIOSim trapezoidPivot() {
    return new PivotIOSim(MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID), SimEnvironment.nominal());
  }

  private void run(PivotIOSim io, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
