package org.team11785.starforge.operator.status;

/**
 * Where operator status goes: NetworkTables for the app, or a recorder in tests. Each call is made
 * only when the value changed.
 */
public interface OperatorStatusOutput {
  void grid(String json);

  /** Indexed like the grid's targets; the array is reused, so copy it if you keep it. */
  void filled(boolean[] filledByTarget);

  void selected(String targetId, String pieceId);

  void heldPiece(String pieceId);

  void superstructure(String phase, String currentState, String goalState, boolean atState);

  void aligned(boolean aligned);

  void matchTime(double seconds);

  void redAlliance(boolean red);

  void errorCount(int errors);
}
