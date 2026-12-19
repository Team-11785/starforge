package org.team11785.starforge.operator.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SelectionMessageTest {
  @Test
  void readsTheThreeParts() {
    OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();

    assertTrue(SelectionMessage.readInto("12|C3-High|Cone", inputs));

    assertEquals(12, inputs.sequence);
    assertEquals("C3-High", inputs.selectedTargetId);
    assertEquals("Cone", inputs.pieceType);
  }

  @Test
  void writesWhatItReads() {
    OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();

    SelectionMessage.readInto(SelectionMessage.write(7, "A", "B"), inputs);

    assertEquals(7, inputs.sequence);
    assertEquals("A", inputs.selectedTargetId);
    assertEquals("B", inputs.pieceType);
  }

  @Test
  void ignoresMalformedMessages() {
    OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();
    inputs.sequence = 3;

    assertFalse(SelectionMessage.readInto("", inputs));
    assertFalse(SelectionMessage.readInto("4|only-target", inputs));
    assertFalse(SelectionMessage.readInto("x|A|B", inputs));
    assertFalse(SelectionMessage.readInto("-2|A|B", inputs));
    assertEquals(3, inputs.sequence);
  }
}
