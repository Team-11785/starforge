package org.team11785.starforge.vision.trust;

import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/**
 * A reusable {@code [x, y, heading]} standard deviation, filled once per accepted pose without
 * allocating. Infinity means "measures nothing about this", which the pose estimator ignores.
 */
public class VisionStdDevs {
  private static final int X_ROW = 0;
  private static final int Y_ROW = 1;
  private static final int HEADING_ROW = 2;
  private static final int COLUMN = 0;

  private final Matrix<N3, N1> matrix = VecBuilder.fill(0.0, 0.0, 0.0);
  private double linearMeters;
  private double angularRadians;

  public void set(double linearMeters, double angularRadians) {
    this.linearMeters = linearMeters;
    this.angularRadians = angularRadians;
  }

  public void ignoreTranslation() {
    linearMeters = Double.POSITIVE_INFINITY;
  }

  public void ignoreHeading() {
    angularRadians = Double.POSITIVE_INFINITY;
  }

  public double linearMeters() {
    return linearMeters;
  }

  public double angularRadians() {
    return angularRadians;
  }

  /** The same matrix every call, refreshed from the current values. */
  public Matrix<N3, N1> asMatrix() {
    matrix.set(X_ROW, COLUMN, linearMeters);
    matrix.set(Y_ROW, COLUMN, linearMeters);
    matrix.set(HEADING_ROW, COLUMN, angularRadians);
    return matrix;
  }
}
