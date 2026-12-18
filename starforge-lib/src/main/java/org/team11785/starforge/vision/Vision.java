package org.team11785.starforge.vision;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.List;
import org.littletonrobotics.junction.Logger;

/**
 * AprilTag vision. Every loop each camera reads its frames, drops the bad ones, weighs the rest and
 * hands them to the pose estimator. Build it with {@link VisionFactory}.
 */
public class Vision extends SubsystemBase {
  private static final String ACCEPTED_TOTAL_KEY = "Vision/Summary/AcceptedTotal";

  private final List<VisionCamera> cameras;
  private final AprilTagFieldLayout fieldLayout;
  private long acceptedTotal = 0;

  public Vision(List<VisionCamera> cameras, AprilTagFieldLayout fieldLayout) {
    this.cameras = cameras;
    this.fieldLayout = fieldLayout;
  }

  @Override
  public void periodic() {
    for (VisionCamera camera : cameras) {
      camera.periodic(fieldLayout);
      acceptedTotal += camera.acceptedThisLoop();
    }
    Logger.recordOutput(ACCEPTED_TOTAL_KEY, acceptedTotal);
  }

  public VisionCamera camera(int index) {
    return cameras.get(index);
  }
}
