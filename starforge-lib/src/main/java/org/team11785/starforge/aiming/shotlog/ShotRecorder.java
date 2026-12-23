package org.team11785.starforge.aiming.shotlog;

import org.team11785.starforge.aiming.ready.ShotConditions;

/**
 * Logs every shot for {@code starforge shotmap}. Call {@link #update} each loop after the {@code
 * ShotAimer}, {@link #fired} when a piece leaves, and {@link #mark} from a button when someone sees
 * where it went.
 *
 * <p>The flywheel slows as the piece passes through it, before an exit sensor clears, so the shot
 * is logged as it was a moment earlier.
 */
public class ShotRecorder {
  private static final double HISTORY_SECONDS = 0.5;
  private static final int THIS_LOOP = 1;

  private final ShotLog log;
  private final ShotHistory history;
  private final int loopsFromContactToSensor;
  private int shots = 0;

  /**
   * @param secondsFromContactToSensor how long after the piece first touches the flywheel {@link
   *     #fired} is called; at most half a second
   */
  public ShotRecorder(ShotLog log, double secondsFromContactToSensor, double loopPeriodSeconds) {
    if (!(secondsFromContactToSensor >= 0.0 && secondsFromContactToSensor <= HISTORY_SECONDS)) {
      throw new IllegalArgumentException(
          "contact to sensor must be 0 to " + HISTORY_SECONDS + " s");
    }
    this.log = log;
    history = new ShotHistory(loopsIn(HISTORY_SECONDS, loopPeriodSeconds) + THIS_LOOP);
    loopsFromContactToSensor = loopsIn(secondsFromContactToSensor, loopPeriodSeconds);
  }

  public void update(ShotConditions conditions) {
    history.add(conditions);
  }

  /** A piece just left. Ignored before the first {@link #update}: nothing is known about it. */
  public void fired() {
    if (history.isEmpty()) {
      return;
    }
    shots++;
    log.shot(shots, history.loopsAgo(loopsFromContactToSensor));
  }

  /** Says what happened to the newest shot; marking it again corrects it. */
  public void mark(ShotOutcome outcome) {
    if (shots > 0) {
      log.outcome(shots, outcome);
    }
  }

  public int shots() {
    return shots;
  }

  private static int loopsIn(double seconds, double loopPeriodSeconds) {
    return (int) Math.ceil(seconds / loopPeriodSeconds);
  }
}
