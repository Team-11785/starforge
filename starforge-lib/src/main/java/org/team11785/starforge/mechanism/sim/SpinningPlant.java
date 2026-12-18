package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/** A flywheel, roller, intake or indexer: free to spin, no gravity load. */
public class SpinningPlant extends MotorPlant {
  private static final double STARTING_ANGLE_RADIANS = 0.0;

  public SpinningPlant(
      Gearbox gearbox, double momentOfInertiaKgMetersSquared, SimFriction friction) {
    super(
        gearbox,
        MechanismUnits.rotary(gearbox),
        new ConstantInertia(momentOfInertiaKgMetersSquared),
        new NoLoad(),
        friction,
        SoftLimits.UNLIMITED,
        STARTING_ANGLE_RADIANS);
  }
}
