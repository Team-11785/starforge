package org.team11785.starforge.opmode;

import org.wpilib.driverstation.RobotState;
import org.wpilib.hardware.hal.RobotMode;

/** Lists OpModes of one robot mode on the Driver Station. */
public class DriverStationOpModes implements OpModeRegistry {
  private final RobotMode mode;

  public DriverStationOpModes(RobotMode mode) {
    this.mode = mode;
  }

  @Override
  public long add(String name, String group) {
    long id = RobotState.addOpMode(mode, name, group);
    RobotState.publishOpModes();
    return id;
  }

  @Override
  public long selectedId() {
    return RobotState.getOpModeId();
  }
}
