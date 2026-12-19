package org.team11785.starforge.operator.buttonbox;

/** Pressing this button (1-based) selects the piece type, keeping the selected target. */
public record PieceButton(int button, String pieceId) {}
