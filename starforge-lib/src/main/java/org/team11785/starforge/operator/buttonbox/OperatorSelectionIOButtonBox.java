package org.team11785.starforge.operator.buttonbox;

import org.team11785.starforge.operator.io.OperatorSelectionIO;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;

/**
 * A button box as the selection source. A target button selects its target with the current piece;
 * a piece button changes the piece and re-selects the current target with it. Each press is a new
 * choice (the sequence goes up), and the inputs are logged like the app's, so replay is the same.
 */
public class OperatorSelectionIOButtonBox implements OperatorSelectionIO {
  private final ButtonBoxConfig config;
  private final ButtonPresses presses;
  private String pieceId;

  public OperatorSelectionIOButtonBox(ButtonBoxConfig config, ButtonPresses presses) {
    this.config = config;
    this.presses = presses;
    pieceId = config.startPieceId();
  }

  /** Reads the box on its configured Driver Station port. */
  public OperatorSelectionIOButtonBox(ButtonBoxConfig config) {
    this(config, new GenericHidButtonPresses(config.port()));
  }

  @Override
  public void updateInputs(OperatorSelectionIOInputs inputs) {
    inputs.connected = presses.isConnected();
    readPieceButtons(inputs);
    readTargetButtons(inputs);
  }

  private void readPieceButtons(OperatorSelectionIOInputs inputs) {
    for (int index = 0; index < config.pieceButtons().size(); index++) {
      PieceButton button = config.pieceButtons().get(index);
      if (presses.wasPressed(button.button())) {
        pieceId = button.pieceId();
        choose(inputs, inputs.selectedTargetId);
      }
    }
  }

  private void readTargetButtons(OperatorSelectionIOInputs inputs) {
    for (int index = 0; index < config.targetButtons().size(); index++) {
      TargetButton button = config.targetButtons().get(index);
      if (presses.wasPressed(button.button())) {
        choose(inputs, button.targetId());
      }
    }
  }

  private void choose(OperatorSelectionIOInputs inputs, String targetId) {
    inputs.selectedTargetId = targetId;
    inputs.pieceType = pieceId;
    inputs.sequence++;
  }
}
