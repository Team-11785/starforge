package org.team11785.starforge.mechanism.visualization;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.SubsystemBase;

/**
 * Logs a {@link ComponentPoseLayout} every loop, for example under {@code
 * Mechanism3d/Measured/Components}. Construct it after the mechanisms so its periodic runs after
 * theirs and sees this loop's poses.
 */
public class ComponentPoseLogger extends SubsystemBase {
  private final String key;
  private final ComponentPoseLayout layout;

  public ComponentPoseLogger(String key, ComponentPoseLayout layout) {
    this.key = key;
    this.layout = layout;
  }

  @Override
  public void periodic() {
    layout.update();
    Logger.recordOutput(key, layout.poses());
  }
}
