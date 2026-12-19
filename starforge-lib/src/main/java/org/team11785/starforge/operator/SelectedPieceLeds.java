package org.team11785.starforge.operator;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.feedback.FeedbackRequest;
import org.team11785.starforge.feedback.FeedbackSource;
import org.team11785.starforge.feedback.led.LedSegment;
import org.team11785.starforge.feedback.led.LedState;
import org.team11785.starforge.feedback.led.LedStatus;
import org.team11785.starforge.feedback.led.pattern.SolidPattern;

/**
 * Shows the selected piece's color on the LEDs, so the human player sees what to bring. One request
 * per piece type is made at startup; each loop only the selected one is active. Register it with
 * {@link LedStatus#addSource}.
 */
public class SelectedPieceLeds implements FeedbackSource {
  private static final String STATE_PREFIX = "Piece:";

  private final OperatorSelection selection;
  private final List<FeedbackRequest> requests = new ArrayList<>();

  /**
   * @param priority where the color sits among the robot's LED states (page 23)
   * @param segments the segments to color, or none for the whole strip
   */
  public SelectedPieceLeds(
      OperatorSelection selection, LedStatus leds, int priority, LedSegment... segments) {
    this.selection = selection;
    for (PieceType piece : selection.grid().pieces()) {
      requests.add(leds.request(pieceState(piece, priority), segments));
    }
  }

  @Override
  public void update() {
    int selected = selection.pieceIndex();
    for (int index = 0; index < requests.size(); index++) {
      requests.get(index).setActive(index == selected);
    }
  }

  private static LedState pieceState(PieceType piece, int priority) {
    return new LedState(STATE_PREFIX + piece.id(), priority, new SolidPattern(piece.rgbColor()));
  }
}
