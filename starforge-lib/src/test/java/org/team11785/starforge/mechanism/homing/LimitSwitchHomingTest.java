package org.team11785.starforge.mechanism.homing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.sensor.limit.LimitSwitch;
import org.team11785.starforge.sensor.limit.LimitSwitchIOInputs;
import org.team11785.starforge.sensor.limit.LimitSwitchIOSim;
import org.team11785.starforge.sensor.limit.SimSwitchPlacement;
import org.team11785.starforge.sensor.limit.SwitchSide;

/** The elevator boots above its bottom switch while its rotor sensor thinks it is at the bottom. */
class LimitSwitchHomingTest {
  private static final double BOOTED_ABOVE_METERS = 0.3;
  private static final double SWITCH_ABOVE_BOTTOM_METERS = 0.1;
  private static final double HYSTERESIS_METERS = 0.005;
  private static final double HOMING_VOLTS = -1.5;
  private static final boolean NORMALLY_CLOSED = true;
  private static final int MAX_LOOPS = 250;
  private static final int SETTLE_LOOPS = 50;
  private static final double TOLERANCE_METERS = 0.01;

  /** The switch is read once per loop, so the zero lands up to a loop of homing travel late. */
  private static final double ONE_LOOP_OF_TRAVEL_METERS = 0.03;

  @Test
  void elevatorHomesOnItsBottomSwitch() {
    ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    ElevatorIOSim io =
        new ElevatorIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_METERS));
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    double switchHeight = config.travel().minimum() + SWITCH_ABOVE_BOTTOM_METERS;
    LimitSwitch bottomSwitch =
        new LimitSwitch(
            new LimitSwitchIOSim(
                io.truth(),
                new SimSwitchPlacement(switchHeight, HYSTERESIS_METERS, SwitchSide.BELOW),
                NORMALLY_CLOSED),
            new LimitSwitchIOInputs(),
            new NoInputsLog());
    LimitSwitchHoming homing =
        new LimitSwitchHoming(
            new SimHomingTarget(io, inputs),
            bottomSwitch,
            new LimitSwitchHomingSettings(HOMING_VOLTS, switchHeight));

    homing.start();
    boolean found = false;
    for (int loop = 0; loop < MAX_LOOPS && !found; loop++) {
      bottomSwitch.refresh();
      io.updateInputs(inputs);
      found = homing.update();
    }
    assertTrue(found);
    homing.finish();
    for (int loop = 0; loop < SETTLE_LOOPS; loop++) {
      io.updateInputs(inputs);
    }

    assertEquals(switchHeight, inputs.positionMeters, TOLERANCE_METERS);
    assertEquals(io.truth().position(), inputs.positionMeters, ONE_LOOP_OF_TRAVEL_METERS);
  }
}
