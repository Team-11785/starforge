package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * An elevator carriage on a tilted mast, stopped by its travel limits. The moving mass may change
 * with height (a stage picked up) and gravity follows it.
 */
public class ElevatorPlant extends MotorPlant {
  public ElevatorPlant(
      Gearbox gearbox,
      double drumRadiusMeters,
      InertiaSource movingMass,
      double mastAngleRadians,
      SoftLimits travel,
      SimFriction friction,
      double startingHeightMeters) {
    super(
        gearbox,
        MechanismUnits.linear(gearbox, drumRadiusMeters),
        movingMass,
        new ElevatorGravityLoad(movingMass, mastAngleRadians),
        friction,
        travel,
        startingHeightMeters);
  }
}
