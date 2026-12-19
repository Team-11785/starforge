package org.team11785.starforge.operator;

import org.team11785.starforge.operator.io.OperatorSelectionIO;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.sensor.InputsLog;
import org.team11785.starforge.sensor.SensorRefresh;

/**
 * The operator's chosen target and piece, read once per loop from the logged inputs. A new choice
 * (a new sequence number) is accepted only when the target is in the grid and takes the piece;
 * otherwise the last accepted choice stays. Everything is decided from the inputs, so replay makes
 * the same choices. Add it to the robot's {@code SensorRefreshGroup}, or call {@link #refresh()}
 * before anything reads it.
 */
public class OperatorSelection implements SensorRefresh {
  private final TargetGrid grid;
  private final OperatorSelectionIO io;
  private final OperatorSelectionIOInputs inputs;
  private final InputsLog log;
  private long lastSequence = 0;
  private int targetIndex = TargetGrid.NOT_FOUND;
  private int pieceIndex = TargetGrid.NOT_FOUND;
  private int rejectedCount = 0;
  private boolean changedThisLoop = false;

  /**
   * @param inputs an {@code OperatorSelectionIOInputsAutoLogged} on the robot, the plain class in
   *     tests
   * @param log logs {@code inputs} (an {@code AdvantageKitInputsLog} over the same object)
   */
  public OperatorSelection(
      TargetGrid grid, OperatorSelectionIO io, OperatorSelectionIOInputs inputs, InputsLog log) {
    this.grid = grid;
    this.io = io;
    this.inputs = inputs;
    this.log = log;
  }

  @Override
  public void refresh() {
    io.updateInputs(inputs);
    log.process();
    changedThisLoop = false;
    if (inputs.sequence != lastSequence) {
      lastSequence = inputs.sequence;
      acceptWhenValid(grid.indexOf(inputs.selectedTargetId), grid.pieceIndexOf(inputs.pieceType));
    }
  }

  public TargetGrid grid() {
    return grid;
  }

  public boolean hasTarget() {
    return targetIndex != TargetGrid.NOT_FOUND;
  }

  /** The accepted target; check {@link #hasTarget()} first. */
  public OperatorTarget target() {
    if (!hasTarget()) {
      throw new IllegalStateException("no target has been selected");
    }
    return grid.target(targetIndex);
  }

  /** The accepted target's index in the grid, or {@link TargetGrid#NOT_FOUND}. */
  public int targetIndex() {
    return targetIndex;
  }

  /** The accepted piece's index in the grid, or {@link TargetGrid#NOT_FOUND}. */
  public int pieceIndex() {
    return pieceIndex;
  }

  public boolean hasPiece() {
    return pieceIndex != TargetGrid.NOT_FOUND;
  }

  /** The accepted piece; check {@link #hasPiece()} first. */
  public PieceType piece() {
    if (!hasPiece()) {
      throw new IllegalStateException("no piece has been selected");
    }
    return grid.piece(pieceIndex);
  }

  /** True on the loop a new choice was accepted. */
  public boolean changedThisLoop() {
    return changedThisLoop;
  }

  /** How many choices were refused (unknown target, or a piece the target does not take). */
  public int rejectedCount() {
    return rejectedCount;
  }

  public boolean isConnected() {
    return inputs.connected;
  }

  private void acceptWhenValid(int newTargetIndex, int newPieceIndex) {
    if (!isValid(newTargetIndex, newPieceIndex)) {
      rejectedCount++;
      return;
    }
    targetIndex = newTargetIndex;
    pieceIndex = newPieceIndex;
    changedThisLoop = true;
  }

  private boolean isValid(int newTargetIndex, int newPieceIndex) {
    if (newTargetIndex == TargetGrid.NOT_FOUND || newPieceIndex == TargetGrid.NOT_FOUND) {
      return false;
    }
    return grid.target(newTargetIndex).allows(grid.piece(newPieceIndex).id());
  }
}
