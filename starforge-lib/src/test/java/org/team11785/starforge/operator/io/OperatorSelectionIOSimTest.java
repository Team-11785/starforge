package org.team11785.starforge.operator.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.SteppedTestClock;

class OperatorSelectionIOSimTest {
  @Test
  void choosesEachStepWhenItsTimeComes() {
    SteppedTestClock clock = new SteppedTestClock();
    OperatorSelectionIOSim io =
        new OperatorSelectionIOSim(
            List.of(
                new ScriptedSelection(0.05, "A", "Cone"), new ScriptedSelection(0.1, "B", "Cube")),
            clock);
    OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();

    io.updateInputs(inputs);
    assertEquals(0, inputs.sequence);
    assertTrue(inputs.connected);

    clock.step();
    clock.step();
    clock.step();
    io.updateInputs(inputs);
    assertEquals("A", inputs.selectedTargetId);
    assertEquals(1, inputs.sequence);

    clock.step();
    clock.step();
    io.updateInputs(inputs);
    assertEquals("B", inputs.selectedTargetId);
    assertEquals("Cube", inputs.pieceType);
    assertEquals(2, inputs.sequence);
  }
}
