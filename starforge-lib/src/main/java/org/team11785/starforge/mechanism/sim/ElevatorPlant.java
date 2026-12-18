package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.wpilibj.simulation.ElevatorSim;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;

/**
 * WPILib's ElevatorSim with gravity applied along a tilted mast. Gravity is fed in as the
 * equivalent motor voltage, which is exact for a DC motor and lets the mast lean.
 */
public class ElevatorPlant implements SimPlant {
  private static final int VOLTAGE_INPUT = 0;
  private static final boolean WPILIB_VERTICAL_GRAVITY = false;

  private final ElevatorSim sim;
  private final double gravityVolts;

  public ElevatorPlant(
      Gearbox gearbox,
      double drumRadiusMeters,
      double movingMassKg,
      double mastAngleRadians,
      SoftLimits travel) {
    sim =
        new ElevatorSim(
            gearbox.combinedMotors(),
            gearbox.reduction(),
            movingMassKg,
            drumRadiusMeters,
            travel.minimum(),
            travel.maximum(),
            WPILIB_VERTICAL_GRAVITY,
            travel.minimum());
    gravityVolts =
        FeedforwardFromModel.elevator(gearbox, drumRadiusMeters, movingMassKg, mastAngleRadians)
            .kG();
  }

  @Override
  public void setInputVolts(double volts) {
    sim.setInput(VOLTAGE_INPUT, volts - gravityVolts);
  }

  @Override
  public void step(double dtSeconds) {
    sim.update(dtSeconds);
  }

  @Override
  public double position() {
    return sim.getPositionMeters();
  }

  @Override
  public double velocity() {
    return sim.getVelocityMetersPerSecond();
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
