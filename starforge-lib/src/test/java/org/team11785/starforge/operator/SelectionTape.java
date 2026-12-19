package org.team11785.starforge.operator;

import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.sensor.InputsLog;

/**
 * Stands in for AdvantageKit's inputs log: recording, it keeps each loop's selection inputs;
 * replaying, it overwrites the freshly read inputs with the recorded ones, as replay does.
 */
public final class SelectionTape implements InputsLog {
  private final OperatorSelectionIOInputs inputs;
  private final List<OperatorSelectionIOInputs> loops;
  private final boolean replaying;
  private int loop = 0;

  private SelectionTape(
      OperatorSelectionIOInputs inputs, List<OperatorSelectionIOInputs> loops, boolean replaying) {
    this.inputs = inputs;
    this.loops = loops;
    this.replaying = replaying;
  }

  public static SelectionTape recording(OperatorSelectionIOInputs inputs) {
    return new SelectionTape(inputs, new ArrayList<>(), false);
  }

  public SelectionTape replayInto(OperatorSelectionIOInputs replayInputs) {
    return new SelectionTape(replayInputs, loops, true);
  }

  @Override
  public void process() {
    if (replaying) {
      copy(loops.get(loop), inputs);
    } else {
      OperatorSelectionIOInputs snapshot = new OperatorSelectionIOInputs();
      copy(inputs, snapshot);
      loops.add(snapshot);
    }
    loop++;
  }

  private static void copy(OperatorSelectionIOInputs from, OperatorSelectionIOInputs to) {
    to.selectedTargetId = from.selectedTargetId;
    to.pieceType = from.pieceType;
    to.sequence = from.sequence;
    to.connected = from.connected;
  }
}
