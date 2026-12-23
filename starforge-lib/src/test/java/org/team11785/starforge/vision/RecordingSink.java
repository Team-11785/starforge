package org.team11785.starforge.vision;

import java.util.ArrayList;
import java.util.List;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;

/** Remembers every measurement it was given, copying the reused std dev matrix. */
public class RecordingSink implements VisionMeasurementSink {
  public final List<Pose2d> poses = new ArrayList<>();
  public final List<Double> timestamps = new ArrayList<>();
  public final List<double[]> stdDevs = new ArrayList<>();

  @Override
  public void addVisionMeasurement(
      Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> stdDevMatrix) {
    poses.add(visionPose);
    timestamps.add(timestampSeconds);
    stdDevs.add(stdDevMatrix.getData().clone());
  }
}
