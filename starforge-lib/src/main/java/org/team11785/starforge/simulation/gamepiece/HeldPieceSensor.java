package org.team11785.starforge.simulation.gamepiece;

/**
 * What a simulated piece sensor (a beam break, a LaserCAN) reads: whether a piece sits where it
 * looks. A mechanism's sim IO can poll it each loop.
 */
public interface HeldPieceSensor {
  boolean isPieceHeld();
}
