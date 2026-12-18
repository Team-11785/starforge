package org.team11785.starforge.mechanism.homing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.StationaryMount;

/**
 * The mechanism boots above its hard stop while its rotor sensor thinks it is on it. Homing drives
 * down past the soft limit until it stalls, then zeroes at the stop.
 */
class HardStopHomingTest {
  private static final double BOOTED_ABOVE_STOP_METERS = 0.3;
  private static final double BOOTED_ABOVE_STOP_RADIANS = Math.toRadians(40.0);
  private static final double HOMING_VOLTS = -1.5;
  private static final double STALL_AMPS = 20.0;
  private static final double ELEVATOR_STALL_SPEED = 0.01;
  private static final double PIVOT_STALL_SPEED = 0.05;
  private static final int STALL_LOOPS = 5;
  private static final int MAX_LOOPS = 250;
  private static final int SETTLE_LOOPS = 50;
  private static final double TOLERANCE_METERS = 0.005;
  private static final double TOLERANCE_RADIANS = Math.toRadians(1.0);

  @Test
  void elevatorHomesToItsBottomStop() {
    ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    ElevatorIOSim io =
        new ElevatorIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_STOP_METERS));
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    HomingTarget target = new SimHomingTarget(io, inputs);
    HardStopHoming homing =
        new HardStopHoming(
            target,
            new HomingSettings(
                HOMING_VOLTS,
                STALL_AMPS,
                ELEVATOR_STALL_SPEED,
                STALL_LOOPS,
                config.travel().minimum()));

    assertTrue(homeWithin(homing, io, inputs));
    homing.finish();
    settle(io, inputs);
    assertEquals(config.travel().minimum(), inputs.positionMeters, TOLERANCE_METERS);
  }

  @Test
  void pivotHomesToItsLowerStop() {
    PivotConfig config = MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID);
    PivotIOSim io =
        new PivotIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_STOP_RADIANS),
            new StationaryMount());
    PivotIOInputs inputs = new PivotIOInputs();
    HardStopHoming homing =
        new HardStopHoming(
            new SimPivotHomingTarget(io, inputs),
            new HomingSettings(
                HOMING_VOLTS,
                STALL_AMPS,
                PIVOT_STALL_SPEED,
                STALL_LOOPS,
                config.travel().minimum()));
    homing.start();
    boolean atStop = false;
    for (int loop = 0; loop < MAX_LOOPS && !atStop; loop++) {
      io.updateInputs(inputs);
      atStop = homing.update();
    }
    assertTrue(atStop);
    homing.finish();
    for (int loop = 0; loop < SETTLE_LOOPS; loop++) {
      io.updateInputs(inputs);
    }
    assertEquals(config.travel().minimum(), inputs.positionRadians, TOLERANCE_RADIANS);
  }

  @Test
  void movingFreelyIsNotAStall() {
    StallDetector stall = new StallDetector(STALL_AMPS, ELEVATOR_STALL_SPEED, STALL_LOOPS);
    for (int loop = 0; loop < STALL_LOOPS; loop++) {
      assertFalse(stall.update(STALL_AMPS * 2.0, ELEVATOR_STALL_SPEED * 2.0));
    }
  }

  private static boolean homeWithin(
      HardStopHoming homing, ElevatorIOSim io, ElevatorIOInputs inputs) {
    homing.start();
    for (int loop = 0; loop < MAX_LOOPS; loop++) {
      io.updateInputs(inputs);
      if (homing.update()) {
        return true;
      }
    }
    return false;
  }

  private static void settle(ElevatorIOSim io, ElevatorIOInputs inputs) {
    for (int loop = 0; loop < SETTLE_LOOPS; loop++) {
      io.updateInputs(inputs);
    }
  }
}
