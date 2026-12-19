package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.operator.io.OperatorSelectionIONone;
import org.team11785.starforge.operator.io.OperatorSelectionIOSim;
import org.team11785.starforge.operator.io.ScriptedSelection;
import org.team11785.starforge.sensor.NoInputsLog;

/**
 * Log, then replay. On the robot a scripted operator picks targets, one of them refused; in replay
 * there is no app ({@link OperatorSelectionIONone}) and the selection comes only from the logged
 * inputs, yet every loop's accepted target matches.
 */
class OperatorSelectionReplayTest {
  private static final int LOOPS = 100;
  private static final List<ScriptedSelection> SCRIPT =
      List.of(
          new ScriptedSelection(0.2, TestGrids.LOW, TestGrids.BALL),
          new ScriptedSelection(0.6, TestGrids.HIGH, TestGrids.BALL),
          new ScriptedSelection(1.0, TestGrids.HIGH, TestGrids.BOX),
          new ScriptedSelection(1.4, TestGrids.LOW, TestGrids.BOX));

  @Test
  void replayReproducesEverySelection() {
    OperatorSelectionIOInputs robotInputs = new OperatorSelectionIOInputs();
    SelectionTape tape = SelectionTape.recording(robotInputs);
    SteppedTestClock clock = new SteppedTestClock();
    OperatorSelection robot =
        new OperatorSelection(
            TestGrids.twoTargets(), new OperatorSelectionIOSim(SCRIPT, clock), robotInputs, tape);
    List<String> robotLoops = run(robot, clock);

    OperatorSelectionIOInputs replayInputs = new OperatorSelectionIOInputs();
    OperatorSelection replay =
        new OperatorSelection(
            TestGrids.twoTargets(),
            new OperatorSelectionIONone(),
            replayInputs,
            tape.replayInto(replayInputs));

    assertEquals(robotLoops, run(replay, new SteppedTestClock()));
    assertEquals(1, replay.rejectedCount());
  }

  @Test
  void withoutTheLogReplayLosesTheSelection() {
    SteppedTestClock clock = new SteppedTestClock();
    OperatorSelection robot =
        new OperatorSelection(
            TestGrids.twoTargets(),
            new OperatorSelectionIOSim(SCRIPT, clock),
            new OperatorSelectionIOInputs(),
            new NoInputsLog());
    OperatorSelection replay =
        new OperatorSelection(
            TestGrids.twoTargets(),
            new OperatorSelectionIONone(),
            new OperatorSelectionIOInputs(),
            new NoInputsLog());

    assertNotEquals(run(robot, clock), run(replay, new SteppedTestClock()));
  }

  private static List<String> run(OperatorSelection selection, SteppedTestClock clock) {
    List<String> loops = new ArrayList<>();
    for (int loop = 0; loop < LOOPS; loop++) {
      clock.step();
      selection.refresh();
      loops.add(describe(selection));
    }
    return loops;
  }

  private static String describe(OperatorSelection selection) {
    if (!selection.hasTarget()) {
      return "none";
    }
    return selection.target().id()
        + "/"
        + selection.piece().id()
        + "/"
        + selection.changedThisLoop();
  }
}
