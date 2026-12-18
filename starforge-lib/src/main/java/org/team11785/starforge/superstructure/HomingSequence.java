package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.homing.HomingProgress;

/**
 * Homes the superstructure's mechanisms one at a time, in the order given (put the one whose homing
 * is safe with the others anywhere first). A timeout raises the homing alarm.
 */
public class HomingSequence {
  private static final String NOT_BLOCKED = "";
  private static final int NONE_RUNNING = -1;
  private static final int FIRST_MECHANISM = 0;

  private final MechanismHoming[] mechanisms;
  private final SuperstructureAlarms alarms;
  private int running = NONE_RUNNING;
  private boolean timedOutThisRun = false;

  public HomingSequence(SuperstructureAlarms alarms, MechanismHoming... mechanisms) {
    this.alarms = alarms;
    this.mechanisms = mechanisms.clone();
  }

  /** No homing: for superstructures whose mechanisms use absolute encoders. */
  public static HomingSequence none(SuperstructureAlarms alarms) {
    return new HomingSequence(alarms);
  }

  boolean needsRun() {
    return nextToRun(FIRST_MECHANISM) != NONE_RUNNING;
  }

  boolean allHomed() {
    for (MechanismHoming mechanism : mechanisms) {
      if (!mechanism.isHomed()) {
        return false;
      }
    }
    return true;
  }

  boolean isRunning() {
    return running != NONE_RUNNING;
  }

  void start(double nowSeconds) {
    timedOutThisRun = false;
    startFrom(FIRST_MECHANISM, nowSeconds);
  }

  /** Returns true once every mechanism that needed it has run. */
  boolean update(double nowSeconds) {
    if (running == NONE_RUNNING) {
      return true;
    }
    HomingProgress progress = mechanisms[running].update(nowSeconds);
    if (progress == HomingProgress.RUNNING) {
      return false;
    }
    reportTimeout(mechanisms[running], progress);
    startFrom(running + 1, nowSeconds);
    clearAlarmIfAllReachedTheStop();
    return running == NONE_RUNNING;
  }

  void abort() {
    if (running != NONE_RUNNING) {
      mechanisms[running].abort();
      running = NONE_RUNNING;
    }
  }

  void forgetAll() {
    for (MechanismHoming mechanism : mechanisms) {
      mechanism.forget();
    }
  }

  /** What blocks transitions: the mechanism being homed or the first unhomed one, or empty. */
  String blockedText() {
    if (running != NONE_RUNNING) {
      return mechanisms[running].blockedText();
    }
    for (MechanismHoming mechanism : mechanisms) {
      if (!mechanism.isHomed()) {
        return mechanism.blockedText();
      }
    }
    return NOT_BLOCKED;
  }

  private void startFrom(int index, double nowSeconds) {
    running = nextToRun(index);
    if (running != NONE_RUNNING) {
      mechanisms[running].start(nowSeconds);
    }
  }

  private int nextToRun(int index) {
    for (int i = index; i < mechanisms.length; i++) {
      if (mechanisms[i].needsRun()) {
        return i;
      }
    }
    return NONE_RUNNING;
  }

  private void reportTimeout(MechanismHoming mechanism, HomingProgress progress) {
    if (progress == HomingProgress.TIMED_OUT) {
      timedOutThisRun = true;
      alarms.homingTimedOut(mechanism.timeoutText());
    }
  }

  private void clearAlarmIfAllReachedTheStop() {
    if (running == NONE_RUNNING && !timedOutThisRun) {
      alarms.homingRecovered();
    }
  }
}
