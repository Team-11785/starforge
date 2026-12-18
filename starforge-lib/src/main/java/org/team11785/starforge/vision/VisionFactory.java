package org.team11785.starforge.vision;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import java.util.ArrayList;
import java.util.List;
import org.team11785.starforge.vision.pipeline.CameraProcessor;
import org.team11785.starforge.vision.pipeline.VisionPipeline;
import org.team11785.starforge.vision.reject.RejectionLimits;
import org.team11785.starforge.vision.reject.StandardRejectionRules;
import org.team11785.starforge.vision.trust.DistanceSquaredStdDevModel;
import org.team11785.starforge.vision.trust.FullPoseUse;

/**
 * Builds {@link Vision}. The graph is the same for real, sim and replay; only the {@code VisionIO}
 * in each {@link CameraSetup} differs, which keeps replay faithful.
 */
public final class VisionFactory {
  private VisionFactory() {}

  /**
   * @param estimator where accepted poses go, for example {@code DriveVisionAdapter}
   * @param clock the same clock the camera timestamps use; {@link LoggerVisionClock} on a robot
   */
  public static Vision create(
      List<CameraSetup> cameras,
      AprilTagFieldLayout fieldLayout,
      VisionMeasurementSink estimator,
      VisionClock clock) {
    List<VisionCamera> built = new ArrayList<>(cameras.size());
    for (CameraSetup setup : cameras) {
      built.add(createCamera(setup, estimator, clock));
    }
    return new Vision(built, fieldLayout);
  }

  /** Every standard rejection rule with default limits, distance² trust, full pose used. */
  public static VisionPipeline standardPipeline(
      AprilTagFieldLayout fieldLayout, YawRateSource yawRate, VisionClock clock) {
    return new VisionPipeline(
        StandardRejectionRules.all(
            RejectionLimits.defaults(),
            fieldLayout.getFieldLength(),
            fieldLayout.getFieldWidth(),
            yawRate,
            clock),
        DistanceSquaredStdDevModel.withDefaults(),
        new FullPoseUse());
  }

  private static VisionCamera createCamera(
      CameraSetup setup, VisionMeasurementSink estimator, VisionClock clock) {
    CameraConfig config = setup.config();
    CameraProcessor processor =
        new CameraProcessor(
            setup.pipeline(),
            new LatencyCompensation(config.extraLatencySeconds(), clock),
            config.stdDevFactor(),
            estimator);
    return new VisionCamera(setup.io(), config, processor);
  }
}
