package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.Num;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.system.LinearSystem;
import java.util.function.BiFunction;

/** dx/dt = Ax + Bu of a linear plant, in the form WPILib's numerical integrators take. */
public class LinearDynamics<States extends Num, Inputs extends Num, Outputs extends Num>
    implements BiFunction<Matrix<States, N1>, Matrix<Inputs, N1>, Matrix<States, N1>> {
  private final LinearSystem<States, Inputs, Outputs> plant;

  public LinearDynamics(LinearSystem<States, Inputs, Outputs> plant) {
    this.plant = plant;
  }

  @Override
  public Matrix<States, N1> apply(Matrix<States, N1> state, Matrix<Inputs, N1> input) {
    return plant.getA().times(state).plus(plant.getB().times(input));
  }
}
