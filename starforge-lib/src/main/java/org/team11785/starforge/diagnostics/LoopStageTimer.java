package org.team11785.starforge.diagnostics;

/**
 * Times the stages of one robot loop. Call {@link #startLoop()}, then {@link #endStage} after each
 * stage, then {@link #endLoop()}, which records the whole loop under the total stage. Allocates
 * nothing per loop.
 */
public class LoopStageTimer {
  private static final double MILLISECONDS_PER_MICROSECOND = 0.001;

  private final MicrosecondClock clock;
  private final StageDurationRecorder recorder;
  private final TimedStage totalStage;
  private long loopStartMicroseconds;
  private long stageStartMicroseconds;

  public LoopStageTimer(
      MicrosecondClock clock, StageDurationRecorder recorder, TimedStage totalStage) {
    this.clock = clock;
    this.recorder = recorder;
    this.totalStage = totalStage;
  }

  public void startLoop() {
    loopStartMicroseconds = clock.nowMicroseconds();
    stageStartMicroseconds = loopStartMicroseconds;
  }

  /** Records the time since the previous stage ended and returns it in milliseconds. */
  public double endStage(TimedStage stage) {
    long nowMicroseconds = clock.nowMicroseconds();
    double elapsedMilliseconds = millisecondsBetween(stageStartMicroseconds, nowMicroseconds);
    stageStartMicroseconds = nowMicroseconds;
    recorder.record(stage, elapsedMilliseconds);
    return elapsedMilliseconds;
  }

  /** Records the time since {@link #startLoop()} and returns it in milliseconds. */
  public double endLoop() {
    double elapsedMilliseconds =
        millisecondsBetween(loopStartMicroseconds, clock.nowMicroseconds());
    recorder.record(totalStage, elapsedMilliseconds);
    return elapsedMilliseconds;
  }

  private static double millisecondsBetween(long startMicroseconds, long endMicroseconds) {
    return (endMicroseconds - startMicroseconds) * MILLISECONDS_PER_MICROSECOND;
  }
}
