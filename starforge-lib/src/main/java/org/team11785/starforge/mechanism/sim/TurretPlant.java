package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * A turret: turns about a vertical axis, so gravity does not load it, and stops at the ends of its
 * cable-wrap range.
 */
public class TurretPlant extends MotorPlant {
  public TurretPlant(
      Gearbox gearbox,
      double momentOfInertiaKgMetersSquared,
      SoftLimits cableWrap,
      SimFriction friction,
      double startingAngleRadians) {
    super(
        gearbox,
        MechanismUnits.rotary(gearbox),
        new ConstantInertia(momentOfInertiaKgMetersSquared),
        new NoLoad(),
        friction,
        cableWrap,
        startingAngleRadians);
  }
}
