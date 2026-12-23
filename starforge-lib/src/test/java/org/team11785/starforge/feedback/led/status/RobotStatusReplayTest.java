package org.team11785.starforge.feedback.led.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Log, then replay, for the robot-wide LEDs. In replay the Systemcore is not there: the battery
 * reads the sim's 12.0 V and no alerts are up. With the battery and alert counts logged as inputs
 * every frame matches the robot's; read directly, the low battery, brownout and error states are
 * lost.
 */
class RobotStatusReplayTest {
  private static final double REPLAY_HOST_VOLTS = 12.0;
  private static final String LOW_BATTERY = "LowBattery";
  private static final String BROWNOUT = "Brownout";
  private static final String ERROR = "Error";
  private static final String ENDGAME = "Endgame";

  @Test
  void replayedInputsReproduceEveryFrame() {
    RobotRun robot = recordOnTheRobot();
    assertShows(robot.frames(), LOW_BATTERY, BROWNOUT, ERROR, ENDGAME);

    BatteryInputs batteryInputs = new BatteryInputs();
    AlertCountInputs alertInputs = new AlertCountInputs();
    StatusLedRig replay =
        new StatusLedRig(
            new LoggedBatteryMonitor(
                new ScriptedBatteryIO(REPLAY_HOST_VOLTS),
                batteryInputs,
                robot.batteryTape().replayInto(batteryInputs)),
            new LoggedAlertCounts(
                new FakeAlertCounts(), alertInputs, robot.alertTape().replayInto(alertInputs)));
    runAll(replay);

    assertEquals(robot.frames(), replay.frames());
  }

  @Test
  void readingTheHardwareDirectlyInReplayDiffers() {
    RobotRun robot = recordOnTheRobot();
    StatusLedRig replay =
        new StatusLedRig(
            new LoggedBatteryMonitor(
                new ScriptedBatteryIO(REPLAY_HOST_VOLTS),
                new BatteryInputs(),
                new PassThroughLog()),
            new LoggedAlertCounts(
                new FakeAlertCounts(), new AlertCountInputs(), new PassThroughLog()));
    runAll(replay);

    assertNotEquals(robot.frames(), replay.frames());
  }

  private static RobotRun recordOnTheRobot() {
    ScriptedBatteryIO batteryIo = new ScriptedBatteryIO(REPLAY_HOST_VOLTS);
    FakeAlertCounts alertSource = new FakeAlertCounts();
    BatteryInputs batteryInputs = new BatteryInputs();
    AlertCountInputs alertInputs = new AlertCountInputs();
    BatteryInputsTape batteryTape = BatteryInputsTape.recording(batteryInputs, StatusLedRig.LOOPS);
    AlertInputsTape alertTape = AlertInputsTape.recording(alertInputs, StatusLedRig.LOOPS);
    StatusLedRig robot =
        new StatusLedRig(
            new LoggedBatteryMonitor(batteryIo, batteryInputs, batteryTape),
            new LoggedAlertCounts(alertSource, alertInputs, alertTape));
    for (int loop = 0; loop < StatusLedRig.LOOPS; loop++) {
      StatusLedRig.scriptHardware(loop, batteryIo, alertSource);
      robot.runLoop(loop);
    }
    return new RobotRun(robot.frames(), batteryTape, alertTape);
  }

  private static void runAll(StatusLedRig rig) {
    for (int loop = 0; loop < StatusLedRig.LOOPS; loop++) {
      rig.runLoop(loop);
    }
  }

  private static void assertShows(List<String> frames, String... stateNames) {
    for (String stateName : stateNames) {
      assertTrue(anyStartsWith(frames, stateName), stateName);
    }
  }

  private static boolean anyStartsWith(List<String> frames, String prefix) {
    for (String frame : frames) {
      if (frame.startsWith(prefix)) {
        return true;
      }
    }
    return false;
  }
}
