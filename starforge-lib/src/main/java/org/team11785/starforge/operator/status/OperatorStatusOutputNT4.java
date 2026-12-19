package org.team11785.starforge.operator.status;

import edu.wpi.first.networktables.BooleanArrayPublisher;
import edu.wpi.first.networktables.BooleanPublisher;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.IntegerPublisher;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringPublisher;
import org.team11785.starforge.operator.io.OperatorTopics;

/** Operator status on the {@link OperatorTopics} NetworkTables topics, read by the app. */
public class OperatorStatusOutputNT4 implements OperatorStatusOutput {
  private final StringPublisher grid;
  private final BooleanArrayPublisher filled;
  private final StringPublisher selectedTarget;
  private final StringPublisher selectedPiece;
  private final StringPublisher heldPiece;
  private final StringPublisher phase;
  private final StringPublisher currentState;
  private final StringPublisher goalState;
  private final BooleanPublisher atState;
  private final BooleanPublisher aligned;
  private final DoublePublisher matchTime;
  private final BooleanPublisher redAlliance;
  private final IntegerPublisher errorCount;

  public OperatorStatusOutputNT4() {
    this(NetworkTableInstance.getDefault());
  }

  public OperatorStatusOutputNT4(NetworkTableInstance networkTables) {
    grid = networkTables.getStringTopic(OperatorTopics.GRID).publish();
    filled = networkTables.getBooleanArrayTopic(OperatorTopics.FILLED).publish();
    selectedTarget = networkTables.getStringTopic(OperatorTopics.SELECTED_TARGET).publish();
    selectedPiece = networkTables.getStringTopic(OperatorTopics.SELECTED_PIECE).publish();
    heldPiece = networkTables.getStringTopic(OperatorTopics.HELD_PIECE).publish();
    phase = networkTables.getStringTopic(OperatorTopics.PHASE).publish();
    currentState = networkTables.getStringTopic(OperatorTopics.CURRENT_STATE).publish();
    goalState = networkTables.getStringTopic(OperatorTopics.GOAL_STATE).publish();
    atState = networkTables.getBooleanTopic(OperatorTopics.AT_STATE).publish();
    aligned = networkTables.getBooleanTopic(OperatorTopics.ALIGNED).publish();
    matchTime = networkTables.getDoubleTopic(OperatorTopics.MATCH_TIME).publish();
    redAlliance = networkTables.getBooleanTopic(OperatorTopics.RED_ALLIANCE).publish();
    errorCount = networkTables.getIntegerTopic(OperatorTopics.ERROR_COUNT).publish();
  }

  @Override
  public void grid(String json) {
    grid.set(json);
  }

  @Override
  public void filled(boolean[] filledByTarget) {
    filled.set(filledByTarget);
  }

  @Override
  public void selected(String targetId, String pieceId) {
    selectedTarget.set(targetId);
    selectedPiece.set(pieceId);
  }

  @Override
  public void heldPiece(String pieceId) {
    heldPiece.set(pieceId);
  }

  @Override
  public void superstructure(
      String phaseName, String currentStateName, String goalStateName, boolean atGoalState) {
    phase.set(phaseName);
    currentState.set(currentStateName);
    goalState.set(goalStateName);
    atState.set(atGoalState);
  }

  @Override
  public void aligned(boolean isAligned) {
    aligned.set(isAligned);
  }

  @Override
  public void matchTime(double seconds) {
    matchTime.set(seconds);
  }

  @Override
  public void redAlliance(boolean red) {
    redAlliance.set(red);
  }

  @Override
  public void errorCount(int errors) {
    errorCount.set(errors);
  }
}
