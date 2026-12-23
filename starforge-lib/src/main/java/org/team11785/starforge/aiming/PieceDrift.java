package org.team11785.starforge.aiming;

/**
 * Strategy: how far the launcher's own velocity carries a piece while it flies, as seconds of that
 * velocity. {@link UndampedDrift} keeps it all; {@link DragDrift} lets the air take some of it.
 */
public interface PieceDrift {
  double driftSeconds(double timeOfFlightSeconds);
}
