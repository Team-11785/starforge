package org.team11785.starforge.heading;

import java.util.List;

/**
 * Chains heading sources by priority: the first connected one is used, and the last resort (which
 * is always connected) takes over when none are. {@code [a, b]} becomes {@code FallbackHeading(a,
 * FallbackHeading(b, lastResort))}.
 */
public final class HeadingChain {
  private HeadingChain() {}

  public static HeadingSource of(List<HeadingSource> sourcesByPriority, HeadingSource lastResort) {
    HeadingSource chain = lastResort;
    for (int i = sourcesByPriority.size() - 1; i >= 0; i--) {
      chain = new FallbackHeading(sourcesByPriority.get(i), chain);
    }
    return chain;
  }
}
