package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.system.LinearSystem;
import edu.wpi.first.math.system.NumericalIntegration;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.simulation.FlywheelSim;

/**
 * WPILib's FlywheelSim integrated with Runge-Kutta instead of the matrix exponential, which needs
 * WPILib's native libraries. Same physics, and it runs in plain JUnit tests.
 */
public class RungeKuttaFlywheelSim extends FlywheelSim {
  private final LinearDynamics<N1, N1, N1> dynamics;

  public RungeKuttaFlywheelSim(LinearSystem<N1, N1, N1> plant, DCMotor combinedMotors) {
    super(plant, combinedMotors);
    dynamics = new LinearDynamics<>(plant);
  }

  @Override
  protected Matrix<N1, N1> updateX(Matrix<N1, N1> state, Matrix<N1, N1> input, double dtSeconds) {
    return NumericalIntegration.rkdp(dynamics, state, input, dtSeconds);
  }
}
