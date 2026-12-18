package org.team11785.starforge.feedback.led.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.feedback.ManualClock;
import org.team11785.starforge.feedback.led.DiscardingLedRecorder;
import org.team11785.starforge.feedback.led.LedIOSim;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedStatus;

class RobotStatusLedsTest {
  private static final double EPSILON = 1e-9;
  private static final int LENGTH = 20;
  private static final LedSegment ALL = new LedSegment("All", 0, LENGTH);
  private static final double LOW_VOLTS = 12.0;
  private static final double RESTING_VOLTS = 12.6;

  private ManualClock clock;
  private FakeMatchState match;
  private FakeAlertCounts alerts;
  private FakeBattery battery;
  private EndgameCountdown countdown;
  private DefaultLedStates states;
  private LedStatus leds;

  @BeforeEach
  void setUp() {
    clock = new ManualClock();
    match = new FakeMatchState();
    alerts = new FakeAlertCounts();
    battery = new FakeBattery();
    countdown = new EndgameCountdown(match, EndgameCountdown.DEFAULT_ENDGAME_SECONDS);
    states = new DefaultLedStates(countdown);
    leds =
        new LedStatus(
            LENGTH,
            List.of(ALL),
            states.idle(),
            new LedIOSim(LENGTH),
            new DiscardingLedRecorder(),
            clock);
    RobotStatusInputs inputs =
        new RobotStatusInputs(
            alerts, battery, match, countdown, BatteryStatus.DEFAULT_LOW_RESTING_VOLTS);
    RobotStatusLeds.install(leds, states, inputs);
  }

  @Test
  void disabledWithNoAlertsShowsReadyInTheAllianceColor() {
    match.blue = true;
    leds.update();
    assertSame(states.ready().blue(), leds.shownState(ALL));
  }

  @Test
  void disabledWithAWarningShowsPlainDisabled() {
    match.red = true;
    alerts.warnings = 1;
    leds.update();
    assertSame(states.disabled().red(), leds.shownState(ALL));
  }

  @Test
  void anErrorAlertBeatsDisabled() {
    alerts.errors = 1;
    leds.update();
    assertSame(states.error(), leds.shownState(ALL));
  }

  @Test
  void enabledWithNothingRequestedIsIdle() {
    match.enabled = true;
    leds.update();
    assertSame(states.idle(), leds.shownState(ALL));
  }

  @Test
  void endgameCountdownRunsInTheLastSecondsOfTeleop() {
    match.enabled = true;
    match.teleop = true;
    match.matchTimeSeconds = 10;
    leds.update();
    assertSame(states.endgame(), leds.shownState(ALL));
    assertEquals(0.5, countdown.fraction(), EPSILON);
  }

  @Test
  void endgameIsNotShownBeforeItStarts() {
    match.enabled = true;
    match.teleop = true;
    match.matchTimeSeconds = 60;
    leds.update();
    assertSame(states.idle(), leds.shownState(ALL));
  }

  @Test
  void brownoutIsHeldAfterTheFlagClears() {
    match.enabled = true;
    battery.brownedOut = true;
    leds.update();
    battery.brownedOut = false;
    clock.advanceSeconds(1.0);
    leds.update();
    assertSame(states.brownout(), leds.shownState(ALL));
    clock.advanceSeconds(BatteryStatus.BROWNOUT_HOLD_SECONDS);
    leds.update();
    assertSame(states.idle(), leds.shownState(ALL));
  }

  @Test
  void lowBatteryIsJudgedOnlyWhileDisabled() {
    battery.volts = LOW_VOLTS;
    updateLoops(BatteryStatus.LOW_CONFIRM_LOOPS);
    assertSame(states.lowBattery(), leds.shownState(ALL));
    match.enabled = true;
    leds.update();
    assertSame(states.idle(), leds.shownState(ALL));
  }

  @Test
  void oneLowReadingAtBootDoesNotFlashLowBattery() {
    match.red = true;
    battery.volts = LOW_VOLTS;
    leds.update();
    assertSame(states.ready().red(), leds.shownState(ALL));
    battery.volts = RESTING_VOLTS;
    updateLoops(BatteryStatus.LOW_CONFIRM_LOOPS);
    assertSame(states.ready().red(), leds.shownState(ALL));
  }

  @Test
  void lowBatteryNeedsLoopsInARowBelowTheThreshold() {
    battery.volts = LOW_VOLTS;
    updateLoops(BatteryStatus.LOW_CONFIRM_LOOPS - 1);
    battery.volts = RESTING_VOLTS;
    leds.update();
    battery.volts = LOW_VOLTS;
    updateLoops(BatteryStatus.LOW_CONFIRM_LOOPS - 1);
    assertNotSame(states.lowBattery(), leds.shownState(ALL));
  }

  @Test
  void inputsAreReadBeforeTheStatusesEachLoop() {
    alerts.errors = 1;
    leds.update();
    assertEquals(1, alerts.updates);
    assertEquals(1, battery.updates);
    assertSame(states.error(), leds.shownState(ALL));
  }

  private void updateLoops(int count) {
    for (int i = 0; i < count; i++) {
      leds.update();
    }
  }
}
