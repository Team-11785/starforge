package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;

/**
 * Measures the drive motors' velocity feedforward (kS, kV): points the modules straight, then ramps
 * the voltage until cancelled. Only valid in voltage control mode.
 */
public class FeedforwardCharacterization extends SequentialCommandGroup {
  private static final double ORIENT_SECONDS = 2.0;

  public FeedforwardCharacterization(Drive drive) {
    addCommands(
        new PointModules(drive, Rotation2d.kZero, ORIENT_SECONDS), new FeedforwardRamp(drive));
  }
}
