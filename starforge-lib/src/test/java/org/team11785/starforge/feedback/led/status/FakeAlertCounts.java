package org.team11785.starforge.feedback.led.status;

/** Alert counts the test sets by hand. */
class FakeAlertCounts implements AlertCounts {
  int errors;
  int warnings;
  int updates;

  @Override
  public int activeErrors() {
    return errors;
  }

  @Override
  public int activeWarnings() {
    return warnings;
  }

  @Override
  public void update() {
    updates++;
  }
}
