package org.team11785.starforge.aiming.ballistic;

/**
 * Flies a piece under gravity and quadratic drag with the midpoint (second-order Runge-Kutta)
 * method. Plain Java: it runs in JUnit and needs no maple-sim arena.
 */
public class ProjectileFlight {
  private static final double GRAVITY_METERS_PER_SECOND_SQUARED = 9.80665;
  private static final double HALF = 0.5;
  private static final double DEFAULT_STEP_SECONDS = 0.001;

  private final double dragPerSpeedSquared;
  private final double stepSeconds;

  public ProjectileFlight(DragModel drag) {
    this(drag, DEFAULT_STEP_SECONDS);
  }

  public ProjectileFlight(DragModel drag, double stepSeconds) {
    dragPerSpeedSquared = drag.decelerationPerSpeedSquared();
    this.stepSeconds = stepSeconds;
  }

  public double stepSeconds() {
    return stepSeconds;
  }

  /** Advances the piece by one step. */
  public void step(FlyingProjectile piece) {
    double halfStep = HALF * stepSeconds;
    double dragScale = dragPerSpeedSquared * speedOf(piece.vx, piece.vy, piece.vz);
    double midX = piece.vx - halfStep * dragScale * piece.vx;
    double midY = piece.vy - halfStep * dragScale * piece.vy;
    double midZ = piece.vz - halfStep * (dragScale * piece.vz + GRAVITY_METERS_PER_SECOND_SQUARED);
    double midDragScale = dragPerSpeedSquared * speedOf(midX, midY, midZ);
    piece.x += stepSeconds * midX;
    piece.y += stepSeconds * midY;
    piece.z += stepSeconds * midZ;
    piece.vx -= stepSeconds * midDragScale * midX;
    piece.vy -= stepSeconds * midDragScale * midY;
    piece.vz -= stepSeconds * (midDragScale * midZ + GRAVITY_METERS_PER_SECOND_SQUARED);
    piece.timeSeconds += stepSeconds;
  }

  private static double speedOf(double vx, double vy, double vz) {
    return Math.sqrt(vx * vx + vy * vy + vz * vz);
  }
}
