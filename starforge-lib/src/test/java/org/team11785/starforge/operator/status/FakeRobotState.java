package org.team11785.starforge.operator.status;

import org.team11785.starforge.feedback.led.status.AlertCounts;
import org.team11785.starforge.feedback.led.status.MatchState;
import org.team11785.starforge.superstructure.AtGoal;
import org.team11785.starforge.superstructure.FollowerPhase;

/** Every robot-side value the status publisher reads, set by hand. */
final class FakeRobotState
    implements HeldPiece, SuperstructureStatus, AtGoal, MatchState, AlertCounts {
  String held = HeldPiece.NONE;
  FollowerPhase phase = FollowerPhase.IDLE;
  String current = "Stow";
  String goal = "Stow";
  boolean atState = true;
  boolean aligned = false;
  double matchTime = -1.0;
  boolean red = false;
  int errors = 0;

  @Override
  public String heldPieceId() {
    return held;
  }

  @Override
  public FollowerPhase phase() {
    return phase;
  }

  @Override
  public String currentStateName() {
    return current;
  }

  @Override
  public String goalStateName() {
    return goal;
  }

  @Override
  public boolean isAtGoalState() {
    return atState;
  }

  @Override
  public boolean atGoal() {
    return aligned;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }

  @Override
  public boolean isTeleop() {
    return true;
  }

  @Override
  public double matchTimeSeconds() {
    return matchTime;
  }

  @Override
  public boolean isRedAlliance() {
    return red;
  }

  @Override
  public boolean isBlueAlliance() {
    return !red;
  }

  @Override
  public int activeErrors() {
    return errors;
  }

  @Override
  public int activeWarnings() {
    return 0;
  }
}
