package org.team11785.starforge.vision.trust;

import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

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
