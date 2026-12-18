package org.team11785.starforge.simulation.arena;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import org.ironmaple.simulation.SimulatedArena;

/** The day-1 field: outer walls sized from the AprilTag layout's field length and width. */
public class PerimeterArenaFactory implements ArenaFactory {
  @Override
  public SimulatedArena create(AprilTagFieldLayout fieldLayout) {
    return new NewSeasonArena(FieldPerimeter.outerWalls(fieldLayout));
  }
}
