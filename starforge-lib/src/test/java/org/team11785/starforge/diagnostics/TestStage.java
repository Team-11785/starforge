package org.team11785.starforge.diagnostics;

/** Stages a robot might time, the way a robot's own enum would look. */
enum TestStage implements TimedStage {
  HARDWARE_REFRESH("LoopTime/HardwareRefreshMs"),
  COMMANDS("LoopTime/CommandsMs"),
  TOTAL("LoopTime/TotalMs");

  private final String logKey;

  TestStage(String logKey) {
    this.logKey = logKey;
  }

  @Override
  public String logKey() {
    return logKey;
  }
}
