package org.team11785.starforge.simulation.arena;

import org.ironmaple.simulation.motorsims.SimulatedBattery;

/**
 * The battery the simulated drive runs on. Try {@link #WORN} before trusting a drive at the end of
 * an event.
 *
 * @param restingVolts with nothing running
 * @param resistanceOhms volts lost per amp, wiring included
 */
public record SimBattery(double restingVolts, double resistanceOhms) {
  public static final SimBattery FRESH = new SimBattery(13.0, 0.018);

  /** Charged, but old: it rests almost as high and sags far more. */
  public static final SimBattery WORN = new SimBattery(12.3, 0.03);

  public void install() {
    SimulatedBattery.swap(restingVolts, resistanceOhms);
  }
}
