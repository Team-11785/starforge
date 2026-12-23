package org.team11785.starforge.mechanism.voltagetest;

/** Strategy: how hard a pass pushes as time goes on. */
public interface VoltageShape {
  /** The name logged while the pass runs, such as {@code Ramp}. */
  String name();

  double voltsAt(double seconds);
}
