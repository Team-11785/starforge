package org.team11785.starforge.operator.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.FilledTargets;
import org.team11785.starforge.operator.OperatorSelection;
import org.team11785.starforge.operator.TargetGridJson;
import org.team11785.starforge.operator.chargedup.ChargedUpGrid;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.operator.io.OperatorSelectionIONone;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.superstructure.FollowerPhase;

class OperatorStatusPublisherTest {
  private final OperatorSelectionIOInputs inputs = new OperatorSelectionIOInputs();
  private final OperatorSelection selection =
      new OperatorSelection(
          ChargedUpGrid.build(), new OperatorSelectionIONone(), inputs, new NoInputsLog());
  private final FilledTargets filled = new FilledTargets(selection.grid());
  private final FakeRobotState robot = new FakeRobotState();
  private final RecordingStatusOutput output = new RecordingStatusOutput();
  private final OperatorStatusPublisher publisher =
      new OperatorStatusPublisher(
          new OperatorStatusSources(selection, filled, robot, robot, robot, robot, robot), output);

  @Test
  void sendsTheGridOnceAndEverythingOnTheFirstLoop() {
    publisher.update();

    List<String> calls = output.takeCalls();
    assertEquals("grid", calls.get(0));
    assertEquals(9, calls.size());
    assertEquals(TargetGridJson.write(selection.grid()), publisher.gridJson());
  }

  @Test
  void aQuietLoopSendsNothing() {
    publisher.update();
    output.takeCalls();

    publisher.update();

    assertTrue(output.calls().isEmpty());
  }

  @Test
  void sendsOnlyWhatChanged() {
    publisher.update();
    output.takeCalls();

    robot.phase = FollowerPhase.MOVING;
    robot.goal = ChargedUpGrid.CONE_HIGH_STATE;
    robot.atState = false;
    robot.matchTime = 120.0;
    robot.held = ChargedUpGrid.CONE;
    filled.markFilled(0);
    publisher.update();

    assertEquals(
        List.of(
            "filled [true, false, false, false, false, false, false, false, false, false, false,"
                + " false, false, false, false, false, false, false, false, false, false, false,"
                + " false, false, false, false, false]",
            "held Cone",
            "superstructure MOVING Stow ConeHigh false",
            "matchTime 120.0"),
        output.takeCalls());
  }

  @Test
  void sendsTheAcceptedSelection() {
    publisher.update();
    output.takeCalls();

    inputs.sequence = 1;
    inputs.selectedTargetId = ChargedUpGrid.targetId(1, ChargedUpGrid.HIGH_ROW);
    inputs.pieceType = ChargedUpGrid.CUBE;
    selection.refresh();
    publisher.update();

    assertEquals(List.of("selected C2-High Cube"), output.takeCalls());
  }
}
