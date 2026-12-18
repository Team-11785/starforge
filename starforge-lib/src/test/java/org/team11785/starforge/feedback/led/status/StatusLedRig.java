package org.team11785.starforge.feedback.led.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.team11785.starforge.diagnostics.MicrosecondClock;
import org.team11785.starforge.diagnostics.SteppedClock;
import org.team11785.starforge.feedback.led.DiscardingLedRecorder;
import org.team11785.starforge.feedback.led.LedIOSim;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedStatus;

/**
 * The robot-wide LED states on a logged battery and logged alert counts, run for a scripted match:
 * disabled on a low battery with a brownout, then enabled teleop with an error and a warning, into
 * the endgame. The Driver Station is scripted the same in every run, as AdvantageKit replays it.
 */
final class StatusLedRig {
  static final int LOOPS = 200;
  static final long LOG_START_MICROSECONDS = 30_000_000;
  static final long LOOP_MICROSECONDS = 20_000;
  static final long LOOP_JITTER_MICROSECONDS = 700;

  private static final int LENGTH = 12;
  private static final LedSegment ALL = new LedSegment("All", 0, LENGTH);
  private static final int ENABLE_LOOP = 60;
  private static final int BROWNOUT_LOOP = 20;
  private static final int ERROR_FIRST_LOOP = 100;
  private static final int ERROR_LAST_LOOP = 140;
  private static final int WARNING_LOOP = 150;
  private static final double LOW_VOLTS = 12.1;
  private static final double SAGGING_VOLTS = 11.2;
  private static final double TELEOP_START_SECONDS = 21.0;

  private final SteppedClock clock =
      new SteppedClock(LOG_START_MICROSECONDS, LOOP_MICROSECONDS, LOOP_JITTER_MICROSECONDS);
  private final FakeMatchState match = new FakeMatchState();
  private final LedStatus leds;
  private final List<String> frames = new ArrayList<>();
  private final int[] pixels = new int[LENGTH];

  StatusLedRig(BatteryMonitor battery, AlertCounts alerts) {
    EndgameCountdown endgame =
        new EndgameCountdown(match, EndgameCountdown.DEFAULT_ENDGAME_SECONDS);
    DefaultLedStates states = new DefaultLedStates(endgame);
    leds =
        new LedStatus(
            LENGTH,
            List.of(ALL),
            states.idle(),
            new LedIOSim(LENGTH),
            new DiscardingLedRecorder(),
            clock);
    RobotStatusLeds.install(
        leds,
        states,
        new RobotStatusInputs(
            alerts, battery, match, endgame, BatteryStatus.DEFAULT_LOW_RESTING_VOLTS));
  }

  /** The robot's own battery and alerts, as they really were during the match. */
  static void scriptHardware(int loop, ScriptedBatteryIO battery, FakeAlertCounts alerts) {
    battery.volts = loop < ENABLE_LOOP ? LOW_VOLTS : SAGGING_VOLTS;
    battery.brownedOut = loop == BROWNOUT_LOOP;
    alerts.errors = loop >= ERROR_FIRST_LOOP && loop <= ERROR_LAST_LOOP ? 1 : 0;
    alerts.warnings = loop >= WARNING_LOOP ? 1 : 0;
  }

  void runLoop(int loop) {
    scriptDriverStation(loop);
    leds.update();
    recordFrame();
    clock.nextLoop();
  }

  List<String> frames() {
    return frames;
  }

  private void scriptDriverStation(int loop) {
    match.red = true;
    match.enabled = loop >= ENABLE_LOOP;
    match.teleop = match.enabled;
    match.matchTimeSeconds =
        TELEOP_START_SECONDS
            - (loop - ENABLE_LOOP) * LOOP_MICROSECONDS / MicrosecondClock.MICROSECONDS_PER_SECOND;
  }

  private void recordFrame() {
    leds.pixels().copyRange(0, LENGTH, pixels);
    frames.add(leds.shownState(ALL).name() + Arrays.toString(pixels));
  }
}
