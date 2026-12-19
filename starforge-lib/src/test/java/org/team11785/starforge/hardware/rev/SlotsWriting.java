package org.team11785.starforge.hardware.rev;

import org.junit.jupiter.api.function.Executable;
import org.team11785.starforge.mechanism.config.MechanismGains;

/** Writes gain slots, for assertThrows without a lambda. */
class SlotsWriting implements Executable {
  private final SparkUnits units;
  private final MechanismGains[] slotGains;

  SlotsWriting(SparkUnits units, MechanismGains[] slotGains) {
    this.units = units;
    this.slotGains = slotGains;
  }

  @Override
  public void execute() {
    SparkConfigFactory.slots(
        new RecordingSparkConfigTarget(),
        units,
        slotGains,
        SparkGravityType.CONSTANT,
        SparkFeedforwardPlacement.ON_SPARK);
  }
}
