package org.team11785.starforge.diagnostics;

/** A source of time in microseconds, so timing code can be tested without the roboRIO. */
public interface MicrosecondClock {
  long nowMicroseconds();
}
