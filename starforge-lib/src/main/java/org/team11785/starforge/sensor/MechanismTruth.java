package org.team11785.starforge.sensor;

/**
 * Where a simulated mechanism really is, in mechanism units, whatever its motor encoder reads. Sim
 * sensors read it; {@code PivotIOSim.truth()} and {@code ElevatorIOSim.truth()} supply it.
 */
public interface MechanismTruth {
  double position();

  double velocity();
}
