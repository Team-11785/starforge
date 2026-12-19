package org.team11785.starforge.operator;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a {@link TargetGrid}: pieces first, then targets that name them. Every target's pieces
 * must be pieces of the grid and its cell must be inside the grid.
 */
public class TargetGridBuilder {
  private final String name;
  private final int columns;
  private final int rows;
  private boolean mirroredForRed = false;
  private final List<PieceType> pieces = new ArrayList<>();
  private final List<OperatorTarget> targets = new ArrayList<>();

  public TargetGridBuilder(String name, int columns, int rows) {
    this.name = name;
    this.columns = columns;
    this.rows = rows;
  }

  /** The field is mirrored (2023, 2024), so red's columns read the other way round. */
  public TargetGridBuilder mirroredForRed() {
    mirroredForRed = true;
    return this;
  }

  public TargetGridBuilder piece(PieceType piece) {
    pieces.add(piece);
    return this;
  }

  public TargetGridBuilder target(
      String id,
      int column,
      int row,
      String group,
      List<String> allowedPieces,
      Pose2d bluePose,
      String stateName) {
    return target(new OperatorTarget(id, column, row, group, allowedPieces, bluePose, stateName));
  }

  public TargetGridBuilder target(OperatorTarget target) {
    requireInsideGrid(target);
    requireKnownPieces(target);
    targets.add(target);
    return this;
  }

  public TargetGrid build() {
    return new TargetGrid(name, columns, rows, mirroredForRed, pieces, targets);
  }

  private void requireInsideGrid(OperatorTarget target) {
    boolean columnInside = target.column() >= 0 && target.column() < columns;
    boolean rowInside = target.row() >= 0 && target.row() < rows;
    if (!columnInside || !rowInside) {
      throw new IllegalArgumentException(target.id() + " is outside the grid");
    }
  }

  private void requireKnownPieces(OperatorTarget target) {
    for (String pieceId : target.allowedPieces()) {
      if (!hasPiece(pieceId)) {
        throw new IllegalArgumentException(target.id() + " names an unknown piece: " + pieceId);
      }
    }
  }

  private boolean hasPiece(String pieceId) {
    for (PieceType piece : pieces) {
      if (piece.id().equals(pieceId)) {
        return true;
      }
    }
    return false;
  }
}
