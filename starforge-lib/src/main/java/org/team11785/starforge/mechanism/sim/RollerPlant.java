package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.system.plant.LinearSystemId;
import org.team11785.starforge.mechanism.config.Gearbox;

/** WPILib's DC motor physics for a roller, intake or indexer. */
public class RollerPlant implements SimPlant {
  private static final int VOLTAGE_INPUT = 0;

  private final RungeKuttaDCMotorSim sim;

  public RollerPlant(Gearbox gearbox, double momentOfInertiaKgMetersSquared) {
    sim =
        new RungeKuttaDCMotorSim(
            LinearSystemId.createDCMotorSystem(
                gearbox.combinedMotors(), momentOfInertiaKgMetersSquared, gearbox.reduction()),
            gearbox.combinedMotors());
  }

  @Override
  public void setInputVolts(double volts) {
    sim.setInput(VOLTAGE_INPUT, volts);
  }

  @Override
  public void step(double dtSeconds) {
    sim.update(dtSeconds);
  }

  @Override
  public double position() {
    return sim.getAngularPositionRad();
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
    sim.setState(position, velocity);
  }
}
