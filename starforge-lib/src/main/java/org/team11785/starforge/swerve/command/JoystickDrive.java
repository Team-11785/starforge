package org.team11785.starforge.swerve.command;

import org.team11785.starforge.field.DriverPerspective;
import org.team11785.starforge.input.DriveInput;
import org.team11785.starforge.input.ShapedDriveInput;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.command2.Command;
import org.wpilib.math.filter.SlewRateLimiter;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * Field-relative driving from any {@link DriveInput}, such as {@code XboxDriveInput}.
 *
 * <p>Each axis goes through: deadband, square, slew, scale to real speed, field-relative.
 */
public class JoystickDrive extends Command {
  private static final double DEADBAND = 0.1;
  private static final double TRANSLATION_SLEW_PER_SEC = 3.0;
  private static final double ROTATION_SLEW_PER_SEC = 3.0;

  private final Drive drive;
  private final DriverPerspective perspective = DriverPerspective.ofDriverStation();
  private final DriveInput input;
  private final SlewRateLimiter forwardLimiter = new SlewRateLimiter(TRANSLATION_SLEW_PER_SEC);
  private final SlewRateLimiter leftLimiter = new SlewRateLimiter(TRANSLATION_SLEW_PER_SEC);
  private final SlewRateLimiter rotationLimiter = new SlewRateLimiter(ROTATION_SLEW_PER_SEC);

  public JoystickDrive(Drive drive, DriveInput rawInput) {
    this.drive = drive;
    input = new ShapedDriveInput(rawInput, DEADBAND);
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    forwardLimiter.reset(0.0);
    leftLimiter.reset(0.0);
    rotationLimiter.reset(0.0);
  }

  @Override
  public void execute() {
    double forward = forwardLimiter.calculate(input.forward());
    double left = leftLimiter.calculate(input.left());
    double counterClockwise = rotationLimiter.calculate(input.counterClockwise());

    ChassisVelocities fieldSpeeds =
        new ChassisVelocities(
            forward * drive.getMaxLinearSpeedMetersPerSec(),
            left * drive.getMaxLinearSpeedMetersPerSec(),
            counterClockwise * drive.getMaxAngularSpeedRadPerSec());
    drive.runVelocity(
        fieldSpeeds.toRobotRelative(perspective.headingSeenByDriver(drive.getRotation())));
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
