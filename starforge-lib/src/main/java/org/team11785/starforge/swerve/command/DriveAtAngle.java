package org.team11785.starforge.swerve.command;

import edu.wpi.first.math.controller.ProfiledPIDController;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.field.AllianceFlip;
import org.team11785.starforge.input.DriveInput;
import org.team11785.starforge.input.ShapedDriveInput;
import org.team11785.starforge.swerve.Drive;

/**
 * Snap to angle: the {@link DriveInput}'s translation drives field-relative while a PID holds the
 * robot at a fixed heading. Its rotation axis is ignored.
 */
public class DriveAtAngle extends Command {
  private static final double DEADBAND = 0.1;
  private static final double ANGLE_KP = 5.0;
  private static final double ANGLE_KD = 0.4;
  private static final double ANGLE_MAX_VELOCITY_RAD_PER_SEC = 8.0;
  private static final double ANGLE_MAX_ACCELERATION_RAD_PER_SEC_SQUARED = 20.0;

  private final Drive drive;
  private final DriveInput input;
  private final Rotation2d targetAngle;
  private final ProfiledPIDController angleController =
      new ProfiledPIDController(
          ANGLE_KP,
          0.0,
          ANGLE_KD,
          new TrapezoidProfile.Constraints(
              ANGLE_MAX_VELOCITY_RAD_PER_SEC, ANGLE_MAX_ACCELERATION_RAD_PER_SEC_SQUARED));

  public DriveAtAngle(Drive drive, DriveInput rawInput, Rotation2d targetAngle) {
    this.drive = drive;
    input = new ShapedDriveInput(rawInput, DEADBAND);
    this.targetAngle = targetAngle;
    angleController.enableContinuousInput(-Math.PI, Math.PI);
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    angleController.reset(drive.getRotation().getRadians());
  }

  @Override
  public void execute() {
    double omegaRadPerSec =
        angleController.calculate(drive.getRotation().getRadians(), targetAngle.getRadians());
    ChassisSpeeds fieldSpeeds =
        new ChassisSpeeds(
            input.forward() * drive.getMaxLinearSpeedMetersPerSec(),
            input.left() * drive.getMaxLinearSpeedMetersPerSec(),
            omegaRadPerSec);
    drive.runVelocity(ChassisSpeeds.fromFieldRelativeSpeeds(fieldSpeeds, driverForward()));
  }

  @Override
  public boolean isFinished() {
    return false;
  }

  /** The robot heading measured from the driver's "forward", which flips on the red alliance. */
  private Rotation2d driverForward() {
    if (AllianceFlip.isRedAlliance()) {
      return drive.getRotation().plus(Rotation2d.k180deg);
    }
    return drive.getRotation();
  }
}
