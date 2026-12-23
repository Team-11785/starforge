package org.team11785.starforge.mechanism.sim;

/** A steady battery that remembers what was plugged into it. */
class RecordingBattery extends NominalBattery {
  private ElectricalLoad load;

  @Override
  public void connect(ElectricalLoad newLoad) {
    load = newLoad;
  }

  ElectricalLoad load() {
    return load;
  }
}
