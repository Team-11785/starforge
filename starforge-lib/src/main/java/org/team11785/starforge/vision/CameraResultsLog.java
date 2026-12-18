package org.team11785.starforge.vision;

import edu.wpi.first.math.geometry.Pose3d;
import java.util.List;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.vision.pipeline.CameraResults;
import org.team11785.starforge.vision.reject.RejectReason;

/**
 * Writes one camera's results under {@code Vision/<camera>/}: {@code Accepted}, {@code Rejected},
 * {@code RejectReason} (one per rejected pose), {@code StdDevs} ({@code [x, y, heading]} per
 * accepted pose) and {@code TagPoses}.
 */
public class CameraResultsLog {
  private static final Pose3d[] NO_POSES = new Pose3d[0];

  private final String acceptedKey;
  private final String rejectedKey;
  private final String rejectReasonKey;
  private final String stdDevsKey;
  private final String tagPosesKey;

  public CameraResultsLog(String cameraKey) {
    acceptedKey = cameraKey + "/Accepted";
    rejectedKey = cameraKey + "/Rejected";
    rejectReasonKey = cameraKey + "/RejectReason";
    stdDevsKey = cameraKey + "/StdDevs";
    tagPosesKey = cameraKey + "/TagPoses";
  }

  public void write(CameraResults results) {
    Logger.recordOutput(acceptedKey, results.accepted().toArray(NO_POSES));
    Logger.recordOutput(rejectedKey, results.rejected().toArray(NO_POSES));
    Logger.recordOutput(rejectReasonKey, reasonNames(results.rejectReasons()));
    Logger.recordOutput(stdDevsKey, results.stdDevsFlattened());
    Logger.recordOutput(tagPosesKey, results.tagPoses().toArray(NO_POSES));
  }

  private static String[] reasonNames(List<RejectReason> reasons) {
    String[] names = new String[reasons.size()];
    for (int i = 0; i < names.length; i++) {
      names[i] = reasons.get(i).name();
    }
    return names;
  }
}
