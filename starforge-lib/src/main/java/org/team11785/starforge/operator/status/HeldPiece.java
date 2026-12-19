package org.team11785.starforge.operator.status;

/** Which piece the robot holds, by the grid's piece id. */
public interface HeldPiece {
  /** What {@link #heldPieceId()} returns when the robot holds nothing. */
  String NONE = "";

  String heldPieceId();
}
