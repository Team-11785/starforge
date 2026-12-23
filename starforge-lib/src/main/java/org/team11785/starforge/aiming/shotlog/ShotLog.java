package org.team11785.starforge.aiming.shotlog;

/**
 * Strategy: where {@link ShotRecorder} writes shots. {@link AdvantageKitShotLog} logs under {@code
 * Aiming/Shot/}; tests keep them in memory. Shots are numbered from 1.
 */
public interface ShotLog {
  void shot(int number, ShotMoment moment);

  void outcome(int number, ShotOutcome outcome);
}
