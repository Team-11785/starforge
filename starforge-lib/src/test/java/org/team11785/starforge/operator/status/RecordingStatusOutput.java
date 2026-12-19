package org.team11785.starforge.operator.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Keeps every call as text, in order, so a test can see what was sent and when. */
public final class RecordingStatusOutput implements OperatorStatusOutput {
  private final List<String> calls = new ArrayList<>();

  public List<String> calls() {
    return calls;
  }

  public List<String> takeCalls() {
    List<String> taken = new ArrayList<>(calls);
    calls.clear();
    return taken;
  }

  @Override
  public void grid(String json) {
    calls.add("grid");
  }

  @Override
  public void filled(boolean[] filledByTarget) {
    calls.add("filled " + Arrays.toString(filledByTarget));
  }

  @Override
  public void selected(String targetId, String pieceId) {
    calls.add("selected " + targetId + " " + pieceId);
  }

  @Override
  public void heldPiece(String pieceId) {
    calls.add("held " + pieceId);
  }

  @Override
  public void superstructure(String phase, String currentState, String goalState, boolean atState) {
    calls.add("superstructure " + phase + " " + currentState + " " + goalState + " " + atState);
  }

  @Override
  public void aligned(boolean aligned) {
    calls.add("aligned " + aligned);
  }

  @Override
  public void matchTime(double seconds) {
    calls.add("matchTime " + seconds);
  }

  @Override
  public void redAlliance(boolean red) {
    calls.add("red " + red);
  }

  @Override
  public void errorCount(int errors) {
    calls.add("errors " + errors);
  }
}
