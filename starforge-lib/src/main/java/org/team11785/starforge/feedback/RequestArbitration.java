package org.team11785.starforge.feedback;

import java.util.List;

/** Picks the winning request of a list. Allocates nothing. */
public final class RequestArbitration {
  private RequestArbitration() {}

  /** The highest-priority request active at {@code nowMicroseconds}, or null when none is. */
  public static <S extends Prioritized> PriorityRequest<S> pickActive(
      List<PriorityRequest<S>> requests, long nowMicroseconds) {
    PriorityRequest<S> winner = null;
    int count = requests.size();
    for (int index = 0; index < count; index++) {
      PriorityRequest<S> candidate = requests.get(index);
      if (candidate.activation().isActiveAt(nowMicroseconds) && candidate.beats(winner)) {
        winner = candidate;
      }
    }
    return winner;
  }
}
