package org.team11785.starforge.simulation.arena;

import org.ironmaple.simulation.SimulatedArena;
import org.wpilib.fields.Field;

/** Picks the maple-sim field the simulated robot drives on. */
public interface ArenaFactory {
  SimulatedArena create(Field fieldLayout);
}
