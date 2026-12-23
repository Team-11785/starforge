package org.team11785.starforge.diagnostics;

/**
 * A source of time in microseconds, so timing code can be tested without the Systemcore. Control
 * logic takes {@link ReplayedClock}; {@link FpgaClock} is only for measuring how long code takes.
 */
public interface MicrosecondClock {
  double MICROSECONDS_PER_SECOND = 1_000_000.0;
  long NANOSECONDS_PER_MICROSECOND = 1_000;

  long nowMicroseconds();

  default double nowSeconds() {
    return nowMicroseconds() / MICROSECONDS_PER_SECOND;
  }
}
