package org.team11785.starforge.simulation.arena;

import static org.wpilib.units.Units.Volts;

import org.ironmaple.simulation.motorsims.SimulatedBattery;
import org.team11785.starforge.mechanism.sim.BatteryVoltage;
import org.team11785.starforge.mechanism.sim.ElectricalLoad;

/** The battery the simulated drive runs on, for the mechanisms to share. */
public class DrivetrainBattery implements BatteryVoltage {
  @Override
  public double volts() {
    return SimulatedBattery.getBatteryVoltage().in(Volts);
  }

  @Override
  public void connect(ElectricalLoad load) {
    SimulatedBattery.addElectricalAppliances(new LoadCurrent(load));
  }
}
