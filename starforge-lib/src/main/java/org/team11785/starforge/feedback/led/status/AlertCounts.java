package org.team11785.starforge.feedback.led.status;

/** How many WPILib alerts are active right now. */
public interface AlertCounts {
  int activeErrors();

  int activeWarnings();
}
