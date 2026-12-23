package org.team11785.starforge.aiming.shotlog;

import org.team11785.starforge.aiming.ready.ShotConditions;

/** The last few loops of shot conditions in a ring, so looking back allocates nothing. */
class ShotHistory {
  private final ShotMoment[] moments;
  private int newest = -1;
  private int filled = 0;

  ShotHistory(int loops) {
    moments = new ShotMoment[loops];
    for (int i = 0; i < loops; i++) {
      moments[i] = new ShotMoment();
    }
  }

  void add(ShotConditions conditions) {
    newest = (newest + 1) % moments.length;
    moments[newest].copyFrom(conditions);
    filled = Math.min(filled + 1, moments.length);
  }

  boolean isEmpty() {
    return filled == 0;
  }

  /** The moment that many loops ago, or the oldest one kept. */
  ShotMoment loopsAgo(int loops) {
    int back = Math.max(0, Math.min(loops, filled - 1));
    return moments[Math.floorMod(newest - back, moments.length)];
  }
}
