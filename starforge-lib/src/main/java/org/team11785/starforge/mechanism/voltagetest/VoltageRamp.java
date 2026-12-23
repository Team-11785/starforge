package org.team11785.starforge.mechanism.voltagetest;

/** Rises slowly, so the mechanism is always near its steady speed: this shows kS, kG and kV. */
public record VoltageRamp(double voltsPerSecond) implements VoltageShape {
  @Override
  public String name() {
    return "Ramp";
  }

  @Override
  public double voltsAt(double seconds) {
    return voltsPerSecond * seconds;
  }
}
