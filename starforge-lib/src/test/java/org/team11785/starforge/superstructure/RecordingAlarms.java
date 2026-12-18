package org.team11785.starforge.superstructure;

/** Remembers which superstructure alarms are up and their last text. */
final class RecordingAlarms implements SuperstructureAlarms {
  private static final String NONE = "";

  private boolean edgeAlarmUp = false;
  private boolean homingAlarmUp = false;
  private String edgeText = NONE;
  private String homingText = NONE;

  @Override
  public void edgeTimedOut(String text) {
    edgeAlarmUp = true;
    edgeText = text;
  }

  @Override
  public void edgeRecovered() {
    edgeAlarmUp = false;
  }

  @Override
  public void homingTimedOut(String text) {
    homingAlarmUp = true;
    homingText = text;
  }

  @Override
  public void homingRecovered() {
    homingAlarmUp = false;
  }

  boolean edgeAlarmUp() {
    return edgeAlarmUp;
  }

  boolean homingAlarmUp() {
    return homingAlarmUp;
  }

  String edgeText() {
    return edgeText;
  }

  String homingText() {
    return homingText;
  }
}
