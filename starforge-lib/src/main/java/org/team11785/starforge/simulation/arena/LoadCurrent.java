package org.team11785.starforge.simulation.arena;

import static org.wpilib.units.Units.Amps;

import java.util.function.Supplier;
import org.team11785.starforge.mechanism.sim.ElectricalLoad;
import org.wpilib.units.measure.Current;

/** A mechanism's load the way maple-sim's battery asks for it. */
record LoadCurrent(ElectricalLoad load) implements Supplier<Current> {
  @Override
  public Current get() {
    return Amps.of(load.supplyAmps());
  }
}
