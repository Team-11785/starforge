package org.team11785.starforge.mechanism.guard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.sensor.limit.LimitSwitch;
import org.team11785.starforge.sensor.limit.LimitSwitchIOInputs;
import org.team11785.starforge.sensor.limit.LimitSwitchIONone;
import org.team11785.starforge.sensor.limit.LimitSwitchIOSim;
import org.team11785.starforge.sensor.limit.SimSwitchPlacement;
import org.team11785.starforge.sensor.limit.SwitchSide;

/** A Systemcore top switch stops an elevator driven up open loop, about one loop late. */
class SwitchGuardTest {
  private static final double TOP_SWITCH_METERS = 0.8;
  private static final double HYSTERESIS_METERS = 0.005;
  private static final double UP_VOLTS = 4.0;
  private static final double DOWN_VOLTS = -1.0;
  private static final int LOOPS = 200;
  private static final double MAX_OVERSHOOT_METERS = 0.08;
  private static final double EPSILON = 1e-9;

  @Test
  void guardStopsAtThePressedSwitchAndAllowsBackingOff() {
    ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    ElevatorIOSim sim = new ElevatorIOSim(config, SimEnvironment.nominal());
    LimitSwitch top =
        new LimitSwitch(
            new LimitSwitchIOSim(
                sim.truth(),
                new SimSwitchPlacement(TOP_SWITCH_METERS, HYSTERESIS_METERS, SwitchSide.ABOVE),
                true),
            new LimitSwitchIOInputs(),
            new NoInputsLog());
    LimitSwitch noBottom =
        new LimitSwitch(new LimitSwitchIONone(), new LimitSwitchIOInputs(), new NoInputsLog());
    ElevatorIOSwitchGuard io = new ElevatorIOSwitchGuard(sim, new LimitSwitchGuard(top, noBottom));
    ElevatorIOInputs inputs = new ElevatorIOInputs();

    io.runVoltage(UP_VOLTS);
    for (int loop = 0; loop < LOOPS && !top.pressed(); loop++) {
      top.refresh();
      io.updateInputs(inputs);
    }
    io.updateInputs(inputs);

    assertTrue(top.pressed());
    assertEquals(0.0, inputs.appliedVolts, EPSILON);
    assertTrue(sim.truth().position() < TOP_SWITCH_METERS + MAX_OVERSHOOT_METERS);
    io.runVoltage(UP_VOLTS);
    io.updateInputs(inputs);
    assertEquals(0.0, inputs.appliedVolts, EPSILON);
    io.runVoltage(DOWN_VOLTS);
    io.updateInputs(inputs);
    assertTrue(inputs.appliedVolts < 0.0);
  }
}
