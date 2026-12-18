package org.team11785.starforge.simulation.gamepiece;

/** Where pieces on the field are picked up, such as maple-sim's intake on a bumper side. */
public interface IntakeZone {
  /** Turns collecting on or off for this loop. */
  void run(boolean collecting);

  /**
   * @return true if the zone had a piece and handed it over
   */
  boolean takePiece();
}
