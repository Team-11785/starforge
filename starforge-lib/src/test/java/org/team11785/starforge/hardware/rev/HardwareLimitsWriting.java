package org.team11785.starforge.hardware.rev;

import org.junit.jupiter.api.function.Executable;
import org.team11785.starforge.mechanism.config.HardwareLimits;

/** Writes hardware limits, for assertThrows without a lambda. */
class HardwareLimitsWriting implements Executable {
  private final HardwareLimits limits;

  HardwareLimitsWriting(HardwareLimits limits) {
    this.limits = limits;
  }

  @Override
  public void execute() {
    SparkConfigFactory.hardwareLimits(new RecordingSparkConfigTarget(), limits);
  }
}
