package org.team11785.starforge.superstructure;

import org.team11785.starforge.diagnostics.MicrosecondClock;

/**
 * One superstructure loop without the command library: advance the follower on the injected clock,
 * then record it. {@link Superstructure#periodic()} runs exactly this, so a plain test of it covers
 * the subsystem's loop.
 */
public class SuperstructureCycle {
  private final GraphFollower follower;
  private final MicrosecondClock clock;
  private final SuperstructureRecorder recorder;

  public SuperstructureCycle(
      GraphFollower follower, MicrosecondClock clock, SuperstructureRecorder recorder) {
    this.follower = follower;
    this.clock = clock;
    this.recorder = recorder;
  }

  public void run() {
    follower.update(clock.nowSeconds());
    recorder.record(follower);
  }

  public GraphFollower follower() {
    return follower;
  }
}
