package org.team11785.starforge.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RobotModeTest {
  private static final boolean ON_ROBORIO = true;
  private static final boolean ON_LAPTOP = false;
  private static final String UNSET = null;

  @Test
  void aRoboRioIsAlwaysReal() {
    assertEquals(RobotMode.REAL, RobotMode.resolve(ON_ROBORIO, "REPLAY"));
  }

  @Test
  void aLaptopIsSimUnlessAskedToReplay() {
    assertEquals(RobotMode.SIM, RobotMode.resolve(ON_LAPTOP, UNSET));
    assertEquals(RobotMode.SIM, RobotMode.resolve(ON_LAPTOP, "SIM"));
  }

  @Test
  void replayIgnoresCase() {
    assertEquals(RobotMode.REPLAY, RobotMode.resolve(ON_LAPTOP, "replay"));
  }
}
