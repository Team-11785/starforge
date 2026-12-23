package org.team11785.starforge.swerve.characterization;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;
import org.wpilib.command2.SequentialCommandGroup;
import org.wpilib.math.geometry.Rotation2d;

/**
 * Measures the drive motors' velocity feedforward (kS, kV): points the modules straight, then ramps
 * the voltage until cancelled. Only valid in voltage control mode.
 */
public class FeedforwardCharacterization extends SequentialCommandGroup {
  private static final double ORIENT_SECONDS = 2.0;

  public FeedforwardCharacterization(Drive drive) {
    addCommands(
        new PointModules(drive, Rotation2d.ZERO, ORIENT_SECONDS), new FeedforwardRamp(drive));
  }
}
