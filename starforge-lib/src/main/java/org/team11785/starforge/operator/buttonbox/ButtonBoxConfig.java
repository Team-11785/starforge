package org.team11785.starforge.operator.buttonbox;

import java.util.List;

/**
 * Which Driver Station port the box is on and what each button selects.
 *
 * @param startPieceId the piece selected before any piece button is pressed
 */
public record ButtonBoxConfig(
    int port,
    List<TargetButton> targetButtons,
    List<PieceButton> pieceButtons,
    String startPieceId) {
  public ButtonBoxConfig {
    targetButtons = List.copyOf(targetButtons);
    pieceButtons = List.copyOf(pieceButtons);
  }
}
