package org.team11785.starforge.diagnostics;

/**
 * A timed part of the robot loop. Robots usually implement this with an enum of their own stages.
 */
public interface TimedStage {
  /** The log key the stage's duration is written to, for example {@code LoopTime/CommandsMs}. */
  String logKey();
}
