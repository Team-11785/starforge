package org.team11785.starforge.aiming.shotlog;

import java.util.ArrayList;
import java.util.List;

/** A {@link ShotLog} that keeps the logged speeds and outcomes for a test to read. */
final class ShotsInMemory implements ShotLog {
  final List<Double> flywheelSpeeds = new ArrayList<>();
  final List<String> outcomes = new ArrayList<>();

  @Override
  public void shot(int number, ShotMoment moment) {
    flywheelSpeeds.add(moment.flywheelRadiansPerSecond());
  }

  @Override
  public void outcome(int number, ShotOutcome outcome) {
    outcomes.add(number + " " + outcome);
  }
}
