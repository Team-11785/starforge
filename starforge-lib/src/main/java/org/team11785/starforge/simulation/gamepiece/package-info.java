/**
 * Game pieces moving through a simulated robot, for any season: a maple-sim intake zone on a bumper
 * side ({@code BumperIntakeZone}), the trip from the intake to the holder ({@code
 * IntakeToHolderFeed}, {@code PieceTravel}), the holder a sensor reads ({@code PieceHolder} as a
 * {@code HeldPieceSensor}), and a launcher that turns a held piece into a maple-sim projectile from
 * a mechanism pose ({@code PieceLauncher}). The game-piece type and arena are passed in. Classes
 * that name maple-sim types need the maple-sim vendordep; the rest is plain, unit-tested Java.
 */
package org.team11785.starforge.simulation.gamepiece;
