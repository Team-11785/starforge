package org.team11785.starforge.operator;

import org.team11785.starforge.operator.io.OperatorSelectionIO;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;

/** A selection source the test sets by hand, one choice at a time. */
final class ScriptedInputsIO implements OperatorSelectionIO {
  private String targetId = "";
  private String pieceType = "";
  private long sequence = 0;
  private boolean connected = true;

  void choose(String newTargetId, String newPieceType) {
    targetId = newTargetId;
    pieceType = newPieceType;
    sequence++;
  }

  void disconnect() {
    connected = false;
  }

  @Override
  public void updateInputs(OperatorSelectionIOInputs inputs) {
    inputs.selectedTargetId = targetId;
    inputs.pieceType = pieceType;
    inputs.sequence = sequence;
    inputs.connected = connected;
  }
}
