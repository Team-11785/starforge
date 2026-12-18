package org.team11785.starforge.mechanism.flywheel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOInputs;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;

class FlywheelIOSimTest {
  private static final double GOAL_RADIANS_PER_SECOND = 400.0;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int SPIN_UP_LOOPS = 2 * LOOPS_PER_SECOND;
  private static final int COAST_LOOPS = LOOPS_PER_SECOND;

  private final FlywheelConfig config = MantaLikeConfigs.flywheel();
  private final FlywheelIOInputs inputs = new FlywheelIOInputs();
  private final FlywheelIOSim io = new FlywheelIOSim(config, SimEnvironment.nominal());

  @Test
  void velocityControlReachesTheGoalWithinTolerance() {
    io.runVelocity(GOAL_RADIANS_PER_SECOND);
    run(SPIN_UP_LOOPS);

    assertEquals(
        GOAL_RADIANS_PER_SECOND,
        inputs.velocityRadiansPerSecond,
        config.toleranceRadiansPerSecond());
    assertTrue(inputs.positionRadians > 0.0);
  }

  @Test
  void stoppingLetsTheFlywheelSlowDown() {
    io.runVelocity(GOAL_RADIANS_PER_SECOND);
    run(SPIN_UP_LOOPS);
    io.stop();
    run(COAST_LOOPS);

    assertTrue(inputs.velocityRadiansPerSecond < GOAL_RADIANS_PER_SECOND);
  }

  private void run(int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
