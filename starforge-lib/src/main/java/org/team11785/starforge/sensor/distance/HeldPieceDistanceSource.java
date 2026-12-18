package org.team11785.starforge.sensor.distance;

import org.team11785.starforge.simulation.gamepiece.HeldPieceSensor;

/**
 * A distance sensor aimed across a game-piece holder: it sees the piece when the game-piece
 * simulation holds one ({@code PieceHolder}) and the far wall otherwise.
 */
public class HeldPieceDistanceSource implements SimDistanceSource {
  private final HeldPieceSensor holder;
  private final double metersToPiece;
  private final double metersToWall;

  public HeldPieceDistanceSource(
      HeldPieceSensor holder, double metersToPiece, double metersToWall) {
    this.holder = holder;
    this.metersToPiece = metersToPiece;
    this.metersToWall = metersToWall;
  }

  @Override
  public double trueDistanceMeters() {
    return holder.isPieceHeld() ? metersToPiece : metersToWall;
  }
}
