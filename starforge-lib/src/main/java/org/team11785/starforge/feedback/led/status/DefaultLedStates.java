package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.feedback.led.LedPriority;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.pattern.BlinkPattern;
import org.team11785.starforge.feedback.led.pattern.BreathePattern;
import org.team11785.starforge.feedback.led.pattern.ChasePattern;
import org.team11785.starforge.feedback.led.pattern.ProgressBarPattern;
import org.team11785.starforge.feedback.led.pattern.ProgressSource;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

/**
 * Starforge's default look. Each state is built once; robots that want other colors build their own
 * {@link LedState}s with the same priorities from {@link LedPriority}.
 */
public final class DefaultLedStates {
  private static final double IDLE_BRIGHTNESS = 0.2;
  private static final double FAST_BLINK_SECONDS = 0.15;
  private static final double ERROR_BREATHE_SECONDS = 1.0;
  private static final double LOW_BATTERY_BLINK_SECONDS = 1.0;
  private static final double DISABLED_BREATHE_SECONDS = 3.0;
  private static final double ALIGNED_BLINK_SECONDS = 0.2;
  private static final int CHASE_LIT_LEDS = 3;
  private static final int CHASE_SPACING = 8;
  private static final double CHASE_LEDS_PER_SECOND = 20;

  private final LedState idle;
  private final LedState intaking;
  private final LedState pieceHeld;
  private final LedState aligned;
  private final LedState endgame;
  private final LedState lowBattery;
  private final LedState error;
  private final LedState brownout;
  private final AllianceStates disabled;
  private final AllianceStates ready;

  public DefaultLedStates(ProgressSource endgameTimeLeft) {
    idle = solid("Idle", LedPriority.IDLE, RgbColor.scaled(RgbColor.WHITE, IDLE_BRIGHTNESS));
    intaking = chase("Intaking", LedPriority.INTAKING, RgbColor.ORANGE, RgbColor.OFF);
    pieceHeld = solid("PieceHeld", LedPriority.PIECE_HELD, RgbColor.GREEN);
    aligned = blink("Aligned", LedPriority.ALIGNED, RgbColor.WHITE, ALIGNED_BLINK_SECONDS);
    endgame =
        new LedState(
            "Endgame",
            LedPriority.ENDGAME,
            new ProgressBarPattern(RgbColor.YELLOW, RgbColor.OFF, endgameTimeLeft));
    lowBattery =
        blink("LowBattery", LedPriority.LOW_BATTERY, RgbColor.ORANGE, LOW_BATTERY_BLINK_SECONDS);
    error = breathe("Error", LedPriority.ERROR, RgbColor.RED, ERROR_BREATHE_SECONDS);
    brownout = blink("Brownout", LedPriority.BROWNOUT, RgbColor.RED, FAST_BLINK_SECONDS);
    disabled = disabledStates();
    ready = readyStates();
  }

  private static AllianceStates disabledStates() {
    return new AllianceStates(
        breathe("DisabledRed", LedPriority.DISABLED, RgbColor.RED, DISABLED_BREATHE_SECONDS),
        breathe("DisabledBlue", LedPriority.DISABLED, RgbColor.BLUE, DISABLED_BREATHE_SECONDS),
        breathe(
            "DisabledNoAlliance", LedPriority.DISABLED, RgbColor.WHITE, DISABLED_BREATHE_SECONDS));
  }

  private static AllianceStates readyStates() {
    return new AllianceStates(
        chase("ReadyRed", LedPriority.ROBOT_READY, RgbColor.GREEN, RgbColor.RED),
        chase("ReadyBlue", LedPriority.ROBOT_READY, RgbColor.GREEN, RgbColor.BLUE),
        chase("ReadyNoAlliance", LedPriority.ROBOT_READY, RgbColor.GREEN, RgbColor.WHITE));
  }

  private static LedState solid(String name, int priority, int color) {
    return new LedState(name, priority, new SolidPattern(color));
  }

  private static LedState blink(String name, int priority, int color, double periodSeconds) {
    return new LedState(name, priority, new BlinkPattern(color, RgbColor.OFF, periodSeconds));
  }

  private static LedState breathe(String name, int priority, int color, double periodSeconds) {
    return new LedState(name, priority, new BreathePattern(color, periodSeconds));
  }

  private static LedState chase(String name, int priority, int color, int background) {
    return new LedState(
        name,
        priority,
        new ChasePattern(color, background, CHASE_LIT_LEDS, CHASE_SPACING, CHASE_LEDS_PER_SECOND));
  }

  public LedState idle() {
    return idle;
  }

  public LedState intaking() {
    return intaking;
  }

  public LedState pieceHeld() {
    return pieceHeld;
  }

  public LedState aligned() {
    return aligned;
  }

  public LedState endgame() {
    return endgame;
  }

  public LedState lowBattery() {
    return lowBattery;
  }

  public LedState error() {
    return error;
  }

  public LedState brownout() {
    return brownout;
  }

  public AllianceStates disabled() {
    return disabled;
  }

  public AllianceStates ready() {
    return ready;
  }
}
