package org.team11785.starforge.simulation.arena;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import java.util.List;
import org.ironmaple.simulation.SimulatedArena;

/**
 * The day-1 field: outer walls sized from the AprilTag layout's field length and width, plus the
 * straight walls the new game puts on the carpet once its drawings are out.
 */
public class PerimeterArenaFactory implements ArenaFactory {
  private final List<WallSegment> gameWalls;

  public PerimeterArenaFactory() {
    this(List.of());
  }

  public PerimeterArenaFactory(List<WallSegment> gameWalls) {
    this.gameWalls = List.copyOf(gameWalls);
  }

  @Override
  public SimulatedArena create(AprilTagFieldLayout fieldLayout) {
    return new NewSeasonArena(FieldPerimeter.outerWalls(fieldLayout).withWalls(gameWalls));
  }
}
