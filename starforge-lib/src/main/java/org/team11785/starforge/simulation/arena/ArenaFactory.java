package org.team11785.starforge.simulation.arena;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import org.ironmaple.simulation.SimulatedArena;

/** Picks the maple-sim field the simulated robot drives on. */
public interface ArenaFactory {
  SimulatedArena create(AprilTagFieldLayout fieldLayout);
}
