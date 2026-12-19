package org.team11785.starforge.operator.buttonbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;

class OperatorSelectionIOButtonBoxTest {
  private static final int PORT = 2;
  private static final int HIGH_BUTTON = 1;
  private static final int LOW_BUTTON = 2;
  private static final int CUBE_BUTTON = 10;
  private static final ButtonBoxConfig CONFIG =
      new ButtonBoxConfig(
          PORT,
          List.of(new TargetButton(HIGH_BUTTON, "High"), new TargetButton(LOW_BUTTON, "Low")),
          List.of(new PieceButton(CUBE_BUTTON, "Cube")),
          "Cone");

  private final FakeButtonPresses presses = new FakeButtonPresses();
  private final OperatorSelectionIOButtonBox box =
      new OperatorSelectionIOButtonBox(CONFIG, presses);
  private final OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();

  @Test
  void aTargetButtonSelectsItsTargetWithTheStartPiece() {
    presses.press(HIGH_BUTTON);
    box.updateInputs(inputs);

    assertEquals("High", inputs.selectedTargetId);
    assertEquals("Cone", inputs.pieceType);
    assertEquals(1, inputs.sequence);
  }

  @Test
  void aPieceButtonReselectsTheSameTarget() {
    presses.press(LOW_BUTTON);
    box.updateInputs(inputs);
    presses.press(CUBE_BUTTON);
    box.updateInputs(inputs);

    assertEquals("Low", inputs.selectedTargetId);
    assertEquals("Cube", inputs.pieceType);
    assertEquals(2, inputs.sequence);
  }

  @Test
  void noPressNoNewChoice() {
    box.updateInputs(inputs);
    box.updateInputs(inputs);

    assertEquals(0, inputs.sequence);
  }

  @Test
  void reportsTheUsbConnection() {
    presses.unplug();
    box.updateInputs(inputs);

    assertFalse(inputs.connected);
  }
}
