package org.team11785.starforge.feedback.led.pattern;

/** How far along something is, from 0 to 1: elevator height, flywheel spin-up, time left. */
public interface ProgressSource {
  double fraction();
}
