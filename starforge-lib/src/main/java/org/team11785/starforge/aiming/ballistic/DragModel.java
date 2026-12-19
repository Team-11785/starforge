package org.team11785.starforge.aiming.ballistic;

/**
 * Quadratic air drag on a piece: deceleration k·|v|·v with k = ½ ρ C_d A / m.
 *
 * @param dragCoefficient about 0.47 for a smooth ball
 * @param crossSectionSquareMeters π r² for a ball
 * @param massKg the piece's mass
 * @param airDensityKgPerCubicMeter 1.225 at sea level
 */
public record DragModel(
    double dragCoefficient,
    double crossSectionSquareMeters,
    double massKg,
    double airDensityKgPerCubicMeter) {
  private static final double HALF = 0.5;
  private static final double SEA_LEVEL_AIR = 1.225;
  private static final double ANY_MASS = 1.0;
  private static final double NO_DRAG = 0.0;
  private static final double NO_AREA = 0.0;

  /** Vacuum: gravity only. */
  public static final DragModel NONE = new DragModel(NO_DRAG, NO_AREA, ANY_MASS, SEA_LEVEL_AIR);

  /** A ball of a diameter and mass at sea level. */
  public static DragModel ball(double diameterMeters, double massKg, double dragCoefficient) {
    double radius = HALF * diameterMeters;
    return new DragModel(dragCoefficient, Math.PI * radius * radius, massKg, SEA_LEVEL_AIR);
  }

  /** k in 1/m: deceleration per speed squared. */
  public double decelerationPerSpeedSquared() {
    return HALF * airDensityKgPerCubicMeter * dragCoefficient * crossSectionSquareMeters / massKg;
  }
}
