package org.team11785.starforge.vision;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import java.util.ArrayList;
import java.util.List;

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
