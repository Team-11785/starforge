package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.SpinInPlace;

/**
 * Measures the wheel radius by spinning in place and comparing heading turn to wheel roll. Needs a
 * gyro: with encoder heading the heading itself comes from the wheel radius, so the answer is
 * circular. Use the tape-measure test then.
 */
public class WheelRadiusSpinCharacterization extends ParallelCommandGroup {
  private static final double MAX_RATE_RAD_PER_SEC = 0.25;
  private static final double RAMP_RAD_PER_SEC_SQUARED = 0.05;
  private static final double ORIENT_SECONDS = 1.0;

  public WheelRadiusSpinCharacterization(Drive drive) {
    addCommands(
        new SpinInPlace(drive, MAX_RATE_RAD_PER_SEC, RAMP_RAD_PER_SEC_SQUARED),
        new SequentialCommandGroup(
            new WaitCommand(ORIENT_SECONDS), new WheelRadiusSpinMeasurement(drive)));
  }
}
