package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.sensor.NoInputsLog;

class OperatorSelectionTest {
  private final ScriptedInputsIO io = new ScriptedInputsIO();
  private final OperatorSelection selection =
      new OperatorSelection(
          TestGrids.twoTargets(), io, new OperatorSelectionIOInputs(), new NoInputsLog());

  @Test
  void startsWithNothingSelected() {
    selection.refresh();

    assertFalse(selection.hasTarget());
    assertFalse(selection.hasPiece());
    assertFalse(selection.changedThisLoop());
  }

  @Test
  void acceptsATargetThatTakesThePiece() {
    io.choose(TestGrids.HIGH, TestGrids.BOX);
    selection.refresh();

    assertEquals(TestGrids.HIGH, selection.target().id());
    assertEquals(TestGrids.BOX, selection.piece().id());
    assertTrue(selection.changedThisLoop());
    selection.refresh();
    assertFalse(selection.changedThisLoop());
  }

  @Test
  void keepsTheLastGoodChoiceWhenThePieceDoesNotFit() {
    io.choose(TestGrids.LOW, TestGrids.BALL);
    selection.refresh();
    io.choose(TestGrids.HIGH, TestGrids.BALL);
    selection.refresh();

    assertEquals(TestGrids.LOW, selection.target().id());
    assertEquals(1, selection.rejectedCount());
  }

  @Test
  void refusesAnUnknownTarget() {
    io.choose("Moon", TestGrids.BALL);
    selection.refresh();

    assertFalse(selection.hasTarget());
    assertEquals(1, selection.rejectedCount());
  }

  @Test
  void choosingTheSameTargetAgainCountsAsANewChoice() {
    io.choose(TestGrids.LOW, TestGrids.BALL);
    selection.refresh();
    selection.refresh();
    io.choose(TestGrids.LOW, TestGrids.BALL);
    selection.refresh();

    assertTrue(selection.changedThisLoop());
  }

  @Test
  void reportsTheConnection() {
    selection.refresh();
    assertTrue(selection.isConnected());

    io.disconnect();
    selection.refresh();
    assertFalse(selection.isConnected());
  }
}
