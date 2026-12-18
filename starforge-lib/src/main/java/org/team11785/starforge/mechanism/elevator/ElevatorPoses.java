package org.team11785.starforge.mechanism.elevator;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation3d;

/**
 * Robot-relative poses of an elevator's stages and carriage along a mast in the x-z plane. WPILib
 * poses are immutable, so they are rebuilt only when the carriage moved; an elevator standing still
 * allocates nothing.
 */
public class ElevatorPoses {
  private final Translation3d mastOrigin;
  private final double mastCos;
  private final double mastSin;
  private final double carriageOffsetMeters;
  private final StageKinematics stages;
  private final double[] stageTravels;
  private final Pose3d[] stagePoses;
  private Pose3d carriagePose = Pose3d.kZero;
  private double lastCarriageTravelMeters = Double.NaN;

  public ElevatorPoses(ElevatorVisualization visualization, double mastAngleRadians) {
    mastOrigin = visualization.mastOrigin();
    mastCos = Math.cos(mastAngleRadians);
    mastSin = Math.sin(mastAngleRadians);
    carriageOffsetMeters = visualization.carriageOffsetMeters();
    stages = visualization.stages();
    stageTravels = new double[stages.stageCount()];
    stagePoses = new Pose3d[stages.stageCount()];
    update(0.0);
  }

  public void update(double carriageTravelMeters) {
    if (carriageTravelMeters == lastCarriageTravelMeters) {
      return;
    }
    lastCarriageTravelMeters = carriageTravelMeters;
    stages.fillStageTravels(carriageTravelMeters, stageTravels);
    for (int stage = 0; stage < stagePoses.length; stage++) {
      stagePoses[stage] = alongMast(stageTravels[stage]);
    }
    carriagePose = alongMast(carriageTravelMeters + carriageOffsetMeters);
  }

  /** Stage poses, innermost-driven first. The array is reused; copy it to keep it. */
  public Pose3d[] stagePoses() {
    return stagePoses;
  }

  public Pose3d carriagePose() {
    return carriagePose;
  }

  private Pose3d alongMast(double distanceMeters) {
    return new Pose3d(
        mastOrigin.getX() + distanceMeters * mastCos,
        mastOrigin.getY(),
        mastOrigin.getZ() + distanceMeters * mastSin,
        Rotation3d.kZero);
  }
}
