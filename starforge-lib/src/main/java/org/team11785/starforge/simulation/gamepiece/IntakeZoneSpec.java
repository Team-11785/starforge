package org.team11785.starforge.simulation.gamepiece;

import org.ironmaple.simulation.IntakeSimulation.IntakeSide;

/**
 * An intake zone on one bumper side.
 *
 * @param pieceType the maple-sim game-piece type it collects, e.g. {@code "Coral"}
 * @param widthMeters along the bumper
 * @param reachMeters how far it sticks out past the bumper; a few centimeters for in-frame intakes
 * @param capacity pieces the zone itself can hold before handing them on
 */
public record IntakeZoneSpec(
    String pieceType, IntakeSide side, double widthMeters, double reachMeters, int capacity) {}
