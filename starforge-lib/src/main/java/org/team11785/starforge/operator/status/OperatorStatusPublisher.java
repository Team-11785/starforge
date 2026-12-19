package org.team11785.starforge.operator.status;

import org.team11785.starforge.operator.TargetGridJson;

/**
 * Sends the robot's side to the operator app: the grid JSON once (written at construction), then
 * each loop only the values that changed. Comparisons are on primitives and on the same string
 * objects, so a loop allocates nothing. Call {@link #update()} once per loop after the selection
 * refreshed.
 */
public class OperatorStatusPublisher {
  private static final int NOTHING_SENT = Integer.MIN_VALUE;
  private static final String NONE = "";

  private final OperatorStatusSources sources;
  private final OperatorStatusOutput output;
  private final String gridJson;
  private int sentFilledChange = NOTHING_SENT;
  private int sentTargetIndex = NOTHING_SENT;
  private int sentPieceIndex = NOTHING_SENT;
  private String sentHeldPiece = null;
  private String sentPhase = null;
  private String sentCurrentState = null;
  private String sentGoalState = null;
  private boolean sentAtState = false;
  private boolean sentAligned = false;
  private double sentMatchTime = Double.NaN;
  private boolean sentRed = false;
  private int sentErrors = NOTHING_SENT;
  private boolean firstUpdate = true;

  public OperatorStatusPublisher(OperatorStatusSources sources, OperatorStatusOutput output) {
    this.sources = sources;
    this.output = output;
    gridJson = TargetGridJson.write(sources.selection().grid());
    output.grid(gridJson);
  }

  /** The JSON sent to the app, written once. */
  public String gridJson() {
    return gridJson;
  }

  /** Sends the grid again, for example after the app reconnected to a restarted robot. */
  public void resendGrid() {
    output.grid(gridJson);
  }

  public void update() {
    sendFilled();
    sendSelected();
    sendHeldPiece();
    sendSuperstructure();
    sendAligned();
    sendMatch();
    sendErrors();
    firstUpdate = false;
  }

  private void sendFilled() {
    int change = sources.filled().changeCount();
    if (change != sentFilledChange) {
      sentFilledChange = change;
      output.filled(sources.filled().flags());
    }
  }

  private void sendSelected() {
    int targetIndex = sources.selection().targetIndex();
    int pieceIndex = sources.selection().pieceIndex();
    if (targetIndex == sentTargetIndex && pieceIndex == sentPieceIndex) {
      return;
    }
    sentTargetIndex = targetIndex;
    sentPieceIndex = pieceIndex;
    output.selected(selectedTargetId(), selectedPieceId());
  }

  private String selectedTargetId() {
    return sources.selection().hasTarget() ? sources.selection().target().id() : NONE;
  }

  private String selectedPieceId() {
    return sources.selection().hasPiece() ? sources.selection().piece().id() : NONE;
  }

  private void sendHeldPiece() {
    String held = sources.heldPiece().heldPieceId();
    if (firstUpdate || !held.equals(sentHeldPiece)) {
      sentHeldPiece = held;
      output.heldPiece(held);
    }
  }

  private void sendSuperstructure() {
    SuperstructureStatus status = sources.superstructure();
    String phase = status.phase().name();
    String current = status.currentStateName();
    String goal = status.goalStateName();
    boolean atState = status.isAtGoalState();
    boolean same =
        phase.equals(sentPhase)
            && current.equals(sentCurrentState)
            && goal.equals(sentGoalState)
            && atState == sentAtState;
    if (firstUpdate || !same) {
      sentPhase = phase;
      sentCurrentState = current;
      sentGoalState = goal;
      sentAtState = atState;
      output.superstructure(phase, current, goal, atState);
    }
  }

  private void sendAligned() {
    boolean aligned = sources.aligned().atGoal();
    if (firstUpdate || aligned != sentAligned) {
      sentAligned = aligned;
      output.aligned(aligned);
    }
  }

  private void sendMatch() {
    double matchTime = sources.match().matchTimeSeconds();
    if (Double.compare(matchTime, sentMatchTime) != 0) {
      sentMatchTime = matchTime;
      output.matchTime(matchTime);
    }
    boolean red = sources.match().isRedAlliance();
    if (firstUpdate || red != sentRed) {
      sentRed = red;
      output.redAlliance(red);
    }
  }

  private void sendErrors() {
    int errors = sources.alerts().activeErrors();
    if (errors != sentErrors) {
      sentErrors = errors;
      output.errorCount(errors);
    }
  }
}
