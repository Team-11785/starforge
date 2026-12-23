package org.team11785.starforge.hardware.phoenix;

import java.util.Queue;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.util.UnitConversions;

/**
 * Empties an odometry-thread queue into an array. Takes only the samples present when it starts, so
 * a sample the thread adds meanwhile waits for the next loop instead of being lost.
 */
public final class QueueDrain {
  private QueueDrain() {}

  public static double[] toDoubles(Queue<Double> queue) {
    double[] values = new double[queue.size()];
    for (int i = 0; i < values.length; i++) {
      values[i] = queue.poll();
    }
    return values;
  }

  public static double[] rotationsToRadians(Queue<Double> rotationsQueue) {
    double[] radians = new double[rotationsQueue.size()];
    for (int i = 0; i < radians.length; i++) {
      radians[i] = UnitConversions.rotationsToRadians(rotationsQueue.poll());
    }
    return radians;
  }

  public static Rotation2d[] rotationsToRotation2d(Queue<Double> rotationsQueue) {
    Rotation2d[] angles = new Rotation2d[rotationsQueue.size()];
    for (int i = 0; i < angles.length; i++) {
      angles[i] = Rotation2d.fromRotations(rotationsQueue.poll());
    }
    return angles;
  }

  public static Rotation2d[] radiansToRotation2d(Queue<Double> radiansQueue) {
    Rotation2d[] angles = new Rotation2d[radiansQueue.size()];
    for (int i = 0; i < angles.length; i++) {
      angles[i] = Rotation2d.fromRadians(radiansQueue.poll());
    }
    return angles;
  }

  public static Rotation2d[] degreesToRotation2d(Queue<Double> degreesQueue) {
    Rotation2d[] angles = new Rotation2d[degreesQueue.size()];
    for (int i = 0; i < angles.length; i++) {
      angles[i] = Rotation2d.fromDegrees(degreesQueue.poll());
    }
    return angles;
  }

  /** For gyros like the NavX whose yaw grows clockwise: each sample is negated. */
  public static Rotation2d[] clockwiseDegreesToRotation2d(Queue<Double> degreesQueue) {
    Rotation2d[] angles = new Rotation2d[degreesQueue.size()];
    for (int i = 0; i < angles.length; i++) {
      angles[i] = Rotation2d.fromDegrees(-degreesQueue.poll());
    }
    return angles;
  }
}
