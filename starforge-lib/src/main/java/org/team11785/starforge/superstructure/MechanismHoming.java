package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.homing.HomingProgress;
import org.team11785.starforge.mechanism.homing.HomingSettings;
import org.team11785.starforge.mechanism.homing.HomingTarget;
import org.team11785.starforge.mechanism.homing.TimedHoming;

/**
 * One mechanism the superstructure homes on its hard stop before any transition. It remembers
 * whether it is homed, and whether its last try timed out so it is not retried every loop.
 */
public class MechanismHoming {
  private static final String TIMEOUT_FORMAT = "Superstructure: %s homing timed out after %.1f s";
  private static final String BLOCKED_PREFIX = "Homing:";

  private final TimedHoming homing;
  private final OnHomingTimeout onTimeout;
  private final String timeoutText;
  private final String blockedText;
  private boolean homed = false;
  private boolean failed = false;

  public MechanismHoming(
      String name,
      HomingTarget target,
      HomingSettings settings,
      double timeoutSeconds,
      OnHomingTimeout onTimeout) {
    homing = new TimedHoming(target, settings, timeoutSeconds);
    this.onTimeout = onTimeout;
    timeoutText = String.format(TIMEOUT_FORMAT, name, timeoutSeconds);
    blockedText = BLOCKED_PREFIX + name;
  }

  void start(double nowSeconds) {
    homing.start(nowSeconds);
  }

  HomingProgress update(double nowSeconds) {
    HomingProgress progress = homing.update(nowSeconds);
    if (progress != HomingProgress.RUNNING) {
      finish(progress);
    }
    return progress;
  }

  /** Stops a run cut short (disabled); it stays unhomed and runs again on the next enable. */
  void abort() {
    homing.finish();
  }

  void forget() {
    homed = false;
    failed = false;
  }

  boolean isHomed() {
    return homed;
  }

  boolean needsRun() {
    return !homed && !failed;
  }

  String timeoutText() {
    return timeoutText;
  }

  String blockedText() {
    return blockedText;
  }

  private void finish(HomingProgress progress) {
    homing.finish();
    boolean reachedStop = progress == HomingProgress.AT_STOP;
    homed = reachedStop || onTimeout.countsAsHomed();
    failed = !reachedStop;
  }
}
