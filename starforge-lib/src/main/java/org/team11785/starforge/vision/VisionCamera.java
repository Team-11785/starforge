package org.team11785.starforge.vision;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import java.util.Optional;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.io.VisionIOInputsAutoLogged;
import org.team11785.starforge.vision.pipeline.CameraProcessor;
import org.team11785.starforge.vision.pipeline.CameraResults;

/** One camera: its IO and logged inputs, its processing chain, and its log keys. */
public class VisionCamera {
  private static final String LOG_PREFIX = "Vision/";

  private final VisionIO io;
  private final VisionIOInputsAutoLogged inputs = new VisionIOInputsAutoLogged();
  private final CameraProcessor processor;
  private final CameraResults results = new CameraResults();
  private final CameraResultsLog log;
  private final String logKey;
  private final Alert disconnectedAlert;

  public VisionCamera(VisionIO io, CameraConfig config, CameraProcessor processor) {
    this.io = io;
    this.processor = processor;
    logKey = LOG_PREFIX + config.name();
    log = new CameraResultsLog(logKey);
    disconnectedAlert =
        new Alert("Vision camera " + config.name() + " is disconnected.", AlertType.kWarning);
  }

  /** Reads and logs this loop's frames, then sends the accepted ones to the estimator. */
  public void periodic(AprilTagFieldLayout fieldLayout) {
    io.updateInputs(inputs);
    Logger.processInputs(logKey, inputs);
    disconnectedAlert.set(!inputs.connected);
    results.clear();
    addTagPoses(fieldLayout);
    processor.process(inputs.poseObservations, results);
    log.write(results);
  }

  public int acceptedThisLoop() {
    return results.accepted().size();
  }

  public TargetObservation latestTargetObservation() {
    return inputs.latestTargetObservation;
  }

  public boolean isConnected() {
    return inputs.connected;
  }

  private void addTagPoses(AprilTagFieldLayout fieldLayout) {
    for (int tagId : inputs.tagIds) {
      Optional<Pose3d> tagPose = fieldLayout.getTagPose(tagId);
      if (tagPose.isPresent()) {
        results.addTagPose(tagPose.get());
      }
    }
  }
}
