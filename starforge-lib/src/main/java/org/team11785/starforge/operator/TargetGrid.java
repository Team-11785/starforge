package org.team11785.starforge.operator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The season's scoring targets as data, shared by the robot and the operator app. Build one with
 * {@link TargetGridBuilder}; lookups by id allocate nothing, so they run every loop.
 */
public final class TargetGrid {
  /** What {@link #indexOf} and {@link #pieceIndexOf} return for an unknown id. */
  public static final int NOT_FOUND = -1;

  private final String name;
  private final int columns;
  private final int rows;
  private final boolean mirroredForRed;
  private final List<PieceType> pieces;
  private final List<OperatorTarget> targets;
  private final Map<String, Integer> targetIndexById = new HashMap<>();
  private final Map<String, Integer> pieceIndexById = new HashMap<>();

  TargetGrid(
      String name,
      int columns,
      int rows,
      boolean mirroredForRed,
      List<PieceType> pieces,
      List<OperatorTarget> targets) {
    this.name = name;
    this.columns = columns;
    this.rows = rows;
    this.mirroredForRed = mirroredForRed;
    this.pieces = List.copyOf(pieces);
    this.targets = List.copyOf(targets);
    indexTargets();
    indexPieces();
  }

  public String name() {
    return name;
  }

  public int columns() {
    return columns;
  }

  public int rows() {
    return rows;
  }

  /**
   * True on a mirrored field (2023, 2024): the red operator sees the columns in the opposite order,
   * so the app draws them reversed. False on a rotationally symmetric field.
   */
  public boolean mirroredForRed() {
    return mirroredForRed;
  }

  public List<PieceType> pieces() {
    return pieces;
  }

  public List<OperatorTarget> targets() {
    return targets;
  }

  public int targetCount() {
    return targets.size();
  }

  public OperatorTarget target(int index) {
    return targets.get(index);
  }

  public int indexOf(String targetId) {
    Integer index = targetIndexById.get(targetId);
    return index == null ? NOT_FOUND : index;
  }

  public PieceType piece(int index) {
    return pieces.get(index);
  }

  public int pieceIndexOf(String pieceId) {
    Integer index = pieceIndexById.get(pieceId);
    return index == null ? NOT_FOUND : index;
  }

  private void indexTargets() {
    for (int index = 0; index < targets.size(); index++) {
      requireUnique(targetIndexById.put(targets.get(index).id(), index), targets.get(index).id());
    }
  }

  private void indexPieces() {
    for (int index = 0; index < pieces.size(); index++) {
      requireUnique(pieceIndexById.put(pieces.get(index).id(), index), pieces.get(index).id());
    }
  }

  private static void requireUnique(Integer previous, String id) {
    if (previous != null) {
      throw new IllegalArgumentException("duplicate id in the grid: " + id);
    }
  }
}
