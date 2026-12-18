package org.team11785.starforge.mechanism.homing;

/** A way to find a mechanism's zero: start, update once per loop until done, then finish. */
public interface HomingProcedure {
  void start();

  /** Call once per loop after the inputs are fresh; true once the reference is found. */
  boolean update();

  /** Zeroes at the reference when it was found; otherwise just stops. */
  void finish();
}
