package org.team11785.starforge.mechanism.sim;

/** Gravity along a tilted mast, from the mass the carriage carries at its height. */
public class ElevatorGravityLoad implements PlantLoad {
  private final InertiaSource movingMass;
  private final double gravityAlongMast;

  public ElevatorGravityLoad(InertiaSource movingMass, double mastAngleRadians) {
    this.movingMass = movingMass;
    gravityAlongMast = SimGravity.METERS_PER_SECOND_SQUARED * Math.sin(mastAngleRadians);
  }

  @Override
  public double opposingEffort(double heightMeters) {
    return movingMass.inertiaAt(heightMeters) * gravityAlongMast;
  }
}
