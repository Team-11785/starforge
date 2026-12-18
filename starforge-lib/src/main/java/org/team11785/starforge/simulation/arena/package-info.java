/**
 * The day-1 sim field for a season maple-sim does not model yet: the outer walls sized from the
 * AprilTag layout ({@code PerimeterArenaFactory}), plus any straight wall the robot adds ({@code
 * FieldPerimeter.withWall}), and no game pieces. {@code NewSeasonArena}, {@code PerimeterFieldMap}
 * and the factories name maple-sim types and need the maple-sim vendordep; {@code FieldPerimeter}
 * and {@code WallSegment} are plain, unit-tested Java.
 */
package org.team11785.starforge.simulation.arena;
