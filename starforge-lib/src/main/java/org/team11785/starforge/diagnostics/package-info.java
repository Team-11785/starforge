/**
 * Clocks and loop timing without allocation. {@link ReplayedClock} is the time control logic reads
 * (replayed by AdvantageKit); {@link FpgaClock} is only for measurements. {@link LoopStageTimer}
 * times the stages of one robot loop, reading a {@link MicrosecondClock} and writing to a {@link
 * StageDurationRecorder}. Robots name their stages with an enum that implements {@link TimedStage};
 * {@code tools/logcheck/check_health.py} reads the resulting {@code LoopTime/} keys.
 */
package org.team11785.starforge.diagnostics;
