package org.team11785.starforge.operator.io;

/**
 * The NetworkTables topics shared with the operator app. They are a contract with the app's {@code
 * OperatorTopics}: change both together.
 */
public final class OperatorTopics {
  public static final String ROOT = "/Operator";
  public static final String SELECTION = ROOT + "/App/Selection";
  public static final String HEARTBEAT = ROOT + "/App/Heartbeat";
  public static final String GRID = ROOT + "/Grid";
  public static final String FILLED = ROOT + "/Status/Filled";
  public static final String SELECTED_TARGET = ROOT + "/Status/SelectedTarget";
  public static final String SELECTED_PIECE = ROOT + "/Status/SelectedPiece";
  public static final String HELD_PIECE = ROOT + "/Status/HeldPiece";
  public static final String PHASE = ROOT + "/Status/Phase";
  public static final String CURRENT_STATE = ROOT + "/Status/CurrentState";
  public static final String GOAL_STATE = ROOT + "/Status/GoalState";
  public static final String AT_STATE = ROOT + "/Status/AtState";
  public static final String ALIGNED = ROOT + "/Status/Aligned";
  public static final String MATCH_TIME = ROOT + "/Status/MatchTime";
  public static final String RED_ALLIANCE = ROOT + "/Status/RedAlliance";
  public static final String ERROR_COUNT = ROOT + "/Status/ErrorCount";

  private OperatorTopics() {}
}
