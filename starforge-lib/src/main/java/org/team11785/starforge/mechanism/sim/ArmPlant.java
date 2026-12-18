package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.wpilibj.simulation.SingleJointedArmSim;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.model.CosineGravity;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;
import org.team11785.starforge.mechanism.model.GravityLoad;

/**
 * WPILib's SingleJointedArmSim with gravity from the arm's real mass and center of mass instead of
 * the uniform-rod assumption, fed in as the equivalent motor voltage. 0 rad is horizontal.
 */
public class ArmPlant implements SimPlant {
  private static final int VOLTAGE_INPUT = 0;
  private static final boolean WPILIB_ROD_GRAVITY = false;

  private final SingleJointedArmSim sim;
  private final GravityLoad gravity = new CosineGravity();
  private final double gravityVoltsAtHorizontal;

  public ArmPlant(
      Gearbox gearbox,
      double momentOfInertiaKgMetersSquared,
      double massKg,
      double centerOfMassRadiusMeters,
      SoftLimits travel,
      double startingAngleRadians) {
    sim =
        new SingleJointedArmSim(
            gearbox.combinedMotors(),
            gearbox.reduction(),
            momentOfInertiaKgMetersSquared,
            centerOfMassRadiusMeters,
            travel.minimum(),
            travel.maximum(),
            WPILIB_ROD_GRAVITY,
            startingAngleRadians);
    gravityVoltsAtHorizontal =
        FeedforwardFromModel.arm(
                gearbox, momentOfInertiaKgMetersSquared, massKg, centerOfMassRadiusMeters)
            .kG();
  }

  @Override
  public void setInputVolts(double volts) {
    double gravityVolts = gravityVoltsAtHorizontal * gravity.kGScale(position());
    sim.setInput(VOLTAGE_INPUT, volts - gravityVolts);
  }

  @Override
  public void step(double dtSeconds) {
    sim.update(dtSeconds);
  }

  @Override
  public double position() {
    return sim.getAngleRads();
  }

  @Override
  public double velocity() {
    return sim.getVelocityRadPerSec();
  }

  @Override
  public double statorCurrentAmps() {
    return sim.getCurrentDrawAmps();
  }

  @Override
  public void reset(double position, double velocity) {
    sim.setState(position, velocity);
  }
}
