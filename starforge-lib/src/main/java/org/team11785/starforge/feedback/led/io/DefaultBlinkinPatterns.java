package org.team11785.starforge.feedback.led.io;

import org.team11785.starforge.feedback.led.status.AllianceStates;
import org.team11785.starforge.feedback.led.status.DefaultLedStates;

/** The closest Blinkin pattern to each of Starforge's default states. */
public final class DefaultBlinkinPatterns {
  private DefaultBlinkinPatterns() {}

  public static BlinkinPatternTable tableFor(DefaultLedStates states) {
    BlinkinPatternTable table =
        new BlinkinPatternTable(BlinkinPattern.DARK_GRAY)
            .with(states.idle(), BlinkinPattern.DARK_GRAY)
            .with(states.intaking(), BlinkinPattern.ORANGE)
            .with(states.pieceHeld(), BlinkinPattern.GREEN)
            .with(states.aligned(), BlinkinPattern.STROBE_WHITE)
            .with(states.endgame(), BlinkinPattern.GOLD)
            .with(states.lowBattery(), BlinkinPattern.HEARTBEAT_RED)
            .with(states.error(), BlinkinPattern.BREATH_RED)
            .with(states.brownout(), BlinkinPattern.STROBE_RED);
    addAlliance(table, states.disabled(), BlinkinPattern.BREATH_RED, BlinkinPattern.BREATH_BLUE);
    addAlliance(table, states.ready(), BlinkinPattern.RED, BlinkinPattern.BLUE);
    return table;
  }

  private static void addAlliance(
      BlinkinPatternTable table, AllianceStates states, BlinkinPattern red, BlinkinPattern blue) {
    table
        .with(states.red(), red)
        .with(states.blue(), blue)
        .with(states.unknown(), BlinkinPattern.BREATH_GRAY);
  }
}
