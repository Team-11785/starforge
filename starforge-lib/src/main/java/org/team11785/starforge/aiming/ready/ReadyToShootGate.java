package org.team11785.starforge.aiming.ready;

import org.team11785.starforge.swerve.align.GoalDebouncer;

/**
 * Open when every check has passed for the debounce time. Reports the first failing check as the
 * blocker, or {@link ShotBlocker#SETTLING} while all pass but the debounce has not run out. Counts
 * the loop time it is given, so tests and replay see the same answer.
 */
public class ReadyToShootGate {
  private final ReadyCheck[] checks;
  private final GoalDebouncer debouncer;
  private ShotBlocker blockedBy = ShotBlocker.SETTLING;
  private boolean ready = false;

  public ReadyToShootGate(ReadyCheck[] checks, double debounceSeconds) {
    this.checks = checks.clone();
    debouncer = new GoalDebouncer(debounceSeconds);
  }

  public boolean update(ShotConditions conditions, double dtSeconds) {
    ShotBlocker failing = firstFailing(conditions);
    ready = debouncer.update(failing == ShotBlocker.NONE, dtSeconds);
    blockedBy = ready ? ShotBlocker.NONE : settlingOr(failing);
    return ready;
  }

  public void reset() {
    debouncer.reset();
    ready = false;
    blockedBy = ShotBlocker.SETTLING;
  }

  public boolean ready() {
    return ready;
  }

  public ShotBlocker blockedBy() {
    return blockedBy;
  }

  private ShotBlocker firstFailing(ShotConditions conditions) {
    for (ReadyCheck check : checks) {
      if (!check.passes(conditions)) {
        return check.blocker();
      }
    }
    return ShotBlocker.NONE;
  }

  private static ShotBlocker settlingOr(ShotBlocker failing) {
    return failing == ShotBlocker.NONE ? ShotBlocker.SETTLING : failing;
  }
}
