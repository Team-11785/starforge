package org.team11785.starforge.mechanism.voltagetest;

/** Jumps to one voltage and stays, so the mechanism speeds up hard: this shows kA. */
public record VoltageStep(double volts) implements VoltageShape {
  @Override
  public String name() {
    return "Step";
  }

  @Override
  public double voltsAt(double seconds) {
    return volts;
  }
}
