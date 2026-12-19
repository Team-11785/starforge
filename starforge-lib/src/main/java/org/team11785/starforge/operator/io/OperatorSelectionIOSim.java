package org.team11785.starforge.operator.io;

import java.util.List;
import org.team11785.starforge.diagnostics.MicrosecondClock;

/**
 * A scripted operator for sim and tests: each {@link ScriptedSelection} is chosen once its time has
 * come, on the injected clock, and the app counts as connected the whole time.
 */
public class OperatorSelectionIOSim implements OperatorSelectionIO {
  private final List<ScriptedSelection> script;
  private final MicrosecondClock clock;
  private final double startSeconds;
  private int nextStep = 0;

  public OperatorSelectionIOSim(List<ScriptedSelection> script, MicrosecondClock clock) {
    this.script = List.copyOf(script);
    this.clock = clock;
    startSeconds = clock.nowSeconds();
  }

  @Override
  public void updateInputs(OperatorSelectionIOInputs inputs) {
    inputs.connected = true;
    double elapsedSeconds = clock.nowSeconds() - startSeconds;
    while (nextStep < script.size() && script.get(nextStep).atSeconds() <= elapsedSeconds) {
      choose(script.get(nextStep), inputs);
      nextStep++;
    }
  }

  private static void choose(ScriptedSelection step, OperatorSelectionIOInputs inputs) {
    inputs.selectedTargetId = step.targetId();
    inputs.pieceType = step.pieceType();
    inputs.sequence++;
  }
}
