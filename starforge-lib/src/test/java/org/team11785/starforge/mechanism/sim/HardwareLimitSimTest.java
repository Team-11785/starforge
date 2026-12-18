package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.LimitSwitchSource;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;

/** A Talon hardware bottom switch with auto-set, simulated. */
class HardwareLimitSimTest {
  private static final boolean NORMALLY_CLOSED = true;
  private static final double MID_HEIGHT_METERS = 0.6;
  private static final double SKIPPED_METERS = 0.08;
  private static final double BOOTED_ABOVE_METERS = 0.2;
  private static final double DOWN_VOLTS = -2.0;
  private static final double UP_VOLTS = 2.0;
  private static final int MOVE_LOOPS = 150;
  private static final double TOLERANCE_METERS = 0.01;

  private final ElevatorConfig base = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorConfig config =
      base.withHardwareLimits(HardwareLimits.reverseHome(NORMALLY_CLOSED, base.travel().minimum()));
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void bottomSwitchReZeroesAfterBeltDrift() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(MID_HEIGHT_METERS);
    run(io, MOVE_LOOPS);
    io.resetHeight(inputs.positionMeters + SKIPPED_METERS);
    run(io, 1);
    assertEquals(SKIPPED_METERS, inputs.positionMeters - io.truth().position(), TOLERANCE_METERS);

    io.runToHeight(config.travel().minimum());
    run(io, MOVE_LOOPS);

    assertTrue(inputs.reverseLimit);
    assertEquals(config.travel().minimum(), io.truth().position(), TOLERANCE_METERS);
    assertEquals(io.truth().position(), inputs.positionMeters, TOLERANCE_METERS);
  }

  @Test
  void bootedOffTheSwitchZeroesTheFirstTimeItIsHit() {
    ElevatorIOSim io =
        new ElevatorIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_METERS));
    run(io, 1);
    assertFalse(inputs.reverseLimit);

    io.runHomingVoltage(DOWN_VOLTS);
    run(io, MOVE_LOOPS);

    assertTrue(inputs.reverseLimit);
    assertEquals(config.travel().minimum(), inputs.positionMeters, TOLERANCE_METERS);
  }

  @Test
  void closedSwitchCutsOutputTowardItButNotAway() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runHomingVoltage(DOWN_VOLTS);
    run(io, 1);
    assertTrue(inputs.reverseLimit);
    assertEquals(0.0, inputs.appliedVolts, TOLERANCE_METERS);

    io.runVoltage(UP_VOLTS);
    run(io, 1);
    assertEquals(UP_VOLTS, inputs.appliedVolts, TOLERANCE_METERS);
  }

  @Test
  void disabledLimitsNeverAssert() {
    ElevatorIOSim io = new ElevatorIOSim(base, SimEnvironment.nominal());
    run(io, 1);

    assertFalse(inputs.reverseLimit);
    assertFalse(LimitSwitchSource.DISABLED.enabled());
  }

  private void run(ElevatorIOSim io, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
