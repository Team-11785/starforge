package org.team11785.starforge.simulation.arena;

import org.ironmaple.simulation.SimulatedArena.FieldMap;

/** maple-sim's obstacle map built from wall segments: each one is a fixed border line. */
public class PerimeterFieldMap extends FieldMap {
  public PerimeterFieldMap(FieldPerimeter perimeter) {
    for (WallSegment wall : perimeter.walls()) {
      addBorderLine(wall.start(), wall.end());
    }
  }
}
