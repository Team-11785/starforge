package org.team11785.starforge.mechanism.config;

/**
 * How motor-controller rotations map to mechanism units. Motor controllers count "mechanism
 * rotations" after the sensor-to-mechanism ratio; for an elevator the ratio is chosen so one of
 * those rotations is one meter, for anything rotary it is one output turn of 2π radians.
 *
 * @param sensorToMechanismRatio rotor rotations per motor-controller mechanism rotation
 * @param unitsPerMechanismRotation mechanism units (m or rad) per motor-controller rotation
 */
public record MechanismUnits(double sensorToMechanismRatio, double unitsPerMechanismRotation) {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;
  private static final double METERS_PER_MECHANISM_ROTATION = 1.0;

  /** Meters of travel for a drum or sprocket of the given radius. */
  public static MechanismUnits linear(Gearbox gearbox, double drumRadiusMeters) {
    return new MechanismUnits(
        gearbox.reduction() / (RADIANS_PER_ROTATION * drumRadiusMeters),
        METERS_PER_MECHANISM_ROTATION);
  }

  /** Radians of output rotation. */
  public static MechanismUnits rotary(Gearbox gearbox) {
    return new MechanismUnits(gearbox.reduction(), RADIANS_PER_ROTATION);
  }

  public double toMechanismRotations(double units) {
    return units / unitsPerMechanismRotation;
  }

  public double toUnits(double mechanismRotations) {
    return mechanismRotations * unitsPerMechanismRotation;
  }

  /** Converts a gain given per mechanism unit into one per motor-controller rotation. */
  public double gainPerMechanismRotation(double gainPerUnit) {
    return gainPerUnit * unitsPerMechanismRotation;
  }

  /** Motor shaft radians per mechanism unit, for back-EMF and current math. */
  public double motorRadiansPerUnit() {
    return sensorToMechanismRatio * RADIANS_PER_ROTATION / unitsPerMechanismRotation;
  }
}
