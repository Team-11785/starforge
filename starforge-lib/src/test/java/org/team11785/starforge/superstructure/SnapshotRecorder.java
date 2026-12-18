package org.team11785.starforge.superstructure;

import java.util.ArrayList;
import java.util.List;

/** Keeps every value the AdvantageKit recorder would log, one line per loop. */
final class SnapshotRecorder implements SuperstructureRecorder {
  private static final String SEPARATOR = "|";

  private final List<String> loops = new ArrayList<>();

  @Override
  public void record(GraphFollower follower) {
    loops.add(
        String.join(
            SEPARATOR,
            follower.current().name(),
            follower.goal().name(),
            follower.nextName(),
            follower.pathText(),
            follower.edgeName(),
            follower.phase().name(),
            Double.toString(follower.edgeElapsedSeconds()),
            follower.blockedBy(),
            Boolean.toString(follower.isHomed())));
  }

  List<String> loops() {
    return loops;
  }
}
