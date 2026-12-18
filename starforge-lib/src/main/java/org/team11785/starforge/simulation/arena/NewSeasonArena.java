package org.team11785.starforge.simulation.arena;

import org.ironmaple.simulation.SimulatedArena;

/**
 * The day-1 sim field for a game maple-sim does not model yet: the walls from a {@link
 * FieldPerimeter} and nothing else. The robot drives, collides with the walls and sees the
 * AprilTags; there are no game pieces and no scoring until maple-sim ships the season's arena.
 */
public class NewSeasonArena extends SimulatedArena {
  public NewSeasonArena(FieldPerimeter perimeter) {
    super(new PerimeterFieldMap(perimeter));
  }

  /** No game pieces: the new game's pieces need a maple-sim model first. */
  @Override
  public void placeGamePiecesOnField() {}
}
