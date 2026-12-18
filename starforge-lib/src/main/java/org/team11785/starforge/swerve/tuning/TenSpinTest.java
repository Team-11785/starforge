package org.team11785.starforge.swerve.tuning;

import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.tuning.TurnCounter;

/**
 * T4: the 10-spin check. Spins in place until the heading source has counted 10 turns (3600°) and
 * stops. Then line the robot up by eye against its start mark and type how far past the mark it
 * really is into Tuning/TenSpin/EyeOffsetDegrees (counter-clockwise positive) while still enabled.
 * Tuning/TenSpin/CorrectionFactor is real turn ÷ reported turn.
 *
 * <p>What it checks depends on the heading source. With encoder heading the heading comes from the
 * module positions, so the factor checks the wheel radius and module geometry (multiply the wheel
 * radius by it). With the T265 gyro it checks the gyro's yaw scale.
 */
public class TenSpinTest extends SequentialCommandGroup {
  private static final String TUNABLE_PREFIX = "/Tuning/TenSpin/";
  private static final double TARGET_DEGREES = 3600.0;
  private static final double DEFAULT_RATE_DEGREES_PER_SEC = 120.0;

  public TenSpinTest(Drive drive) {
    TurnCounter turnCounter = new TurnCounter();
    addCommands(
        new SpinUntilTurned(
            drive,
            new LoggedNetworkNumber(
                TUNABLE_PREFIX + "RateDegreesPerSec", DEFAULT_RATE_DEGREES_PER_SEC),
            TARGET_DEGREES,
            turnCounter),
        new ReportSpinCorrection(
            drive,
            turnCounter,
            TARGET_DEGREES,
            new LoggedNetworkNumber(TUNABLE_PREFIX + "EyeOffsetDegrees", 0.0)));
  }
}
