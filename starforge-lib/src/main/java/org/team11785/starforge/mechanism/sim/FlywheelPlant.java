package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.system.plant.LinearSystemId;
import org.team11785.starforge.mechanism.config.Gearbox;

/** WPILib's flywheel physics, with the output angle integrated alongside. */
public class FlywheelPlant implements SimPlant {
  private static final int VOLTAGE_INPUT = 0;
  private static final double HALF = 0.5;

  private final RungeKuttaFlywheelSim sim;
  private double positionRadians = 0.0;

  public FlywheelPlant(Gearbox gearbox, double momentOfInertiaKgMetersSquared) {
    sim =
        new RungeKuttaFlywheelSim(
            LinearSystemId.createFlywheelSystem(
                gearbox.combinedMotors(), momentOfInertiaKgMetersSquared, gearbox.reduction()),
            gearbox.combinedMotors());
  }

  @Override
  public void setInputVolts(double volts) {
    sim.setInput(VOLTAGE_INPUT, volts);
  }

  @Override
  public void step(double dtSeconds) {
    double velocityBefore = velocity();
    sim.update(dtSeconds);
    positionRadians += HALF * (velocityBefore + velocity()) * dtSeconds;
  }

  @Override
  public double position() {
    return positionRadians;
  }

  @Override
  public double velocity() {
    return sim.getAngularVelocityRadPerSec();
  }

  @Override
  public double statorCurrentAmps() {
    return sim.getCurrentDrawAmps();
  }

  @Override
  public void reset(double position, double velocity) {
    positionRadians = position;
    sim.setAngularVelocity(velocity);
  }
}
