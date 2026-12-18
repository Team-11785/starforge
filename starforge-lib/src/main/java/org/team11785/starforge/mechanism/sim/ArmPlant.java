package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * An arm with gravity from its real mass and center of mass instead of the uniform-rod assumption,
 * measured against world horizontal through its {@link MountMotion}. 0 rad is horizontal when the
 * mount is level. Stopped by its travel limits.
 */
public class ArmPlant extends MotorPlant {
  public ArmPlant(
      Gearbox gearbox,
      double momentOfInertiaKgMetersSquared,
      ArmGravityLoad gravity,
      SoftLimits travel,
      SimFriction friction,
      double startingAngleRadians) {
    super(
        gearbox,
        MechanismUnits.rotary(gearbox),
        new ConstantInertia(momentOfInertiaKgMetersSquared),
        gravity,
        friction,
        travel,
        startingAngleRadians);
  }
}
