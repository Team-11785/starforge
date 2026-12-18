package org.team11785.starforge.feedback.led.io;

import java.util.IdentityHashMap;
import java.util.Map;
import org.team11785.starforge.feedback.led.LedState;

/** Which Blinkin pattern shows each LED state; unlisted states show the fallback. */
public final class BlinkinPatternTable {
  private final Map<LedState, BlinkinPattern> patterns = new IdentityHashMap<>();
  private final BlinkinPattern fallback;

  public BlinkinPatternTable(BlinkinPattern fallback) {
    this.fallback = fallback;
  }

  public BlinkinPatternTable with(LedState state, BlinkinPattern pattern) {
    patterns.put(state, pattern);
    return this;
  }

  public BlinkinPattern patternFor(LedState state) {
    BlinkinPattern pattern = patterns.get(state);
    return pattern == null ? fallback : pattern;
  }
}
