package org.team11785.starforge.vision.trust;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;

/**
 * How far off a vision pose might be (one standard deviation). Bigger means the pose estimator
 * trusts it less.
 */
public record MeasurementStdDevs(double linearMeters, double angularRadians) {
  /** The {@code [x, y, heading]} form the WPILib pose estimator takes. */
  public Matrix<N3, N1> toMatrix() {
    return VecBuilder.fill(linearMeters, linearMeters, angularRadians);
  }
}
