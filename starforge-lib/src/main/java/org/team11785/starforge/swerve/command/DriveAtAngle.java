package org.team11785.starforge.swerve.command;

import org.team11785.starforge.field.DriverPerspective;
import org.team11785.starforge.input.DriveInput;
import org.team11785.starforge.input.ShapedDriveInput;
import org.team11785.starforge.swerve.Drive;
import org.wpilib.command2.Command;
import org.wpilib.math.controller.ProfiledPIDController;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.math.trajectory.TrapezoidProfile;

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
  private final DriverPerspective perspective = DriverPerspective.ofDriverStation();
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
    ChassisVelocities fieldSpeeds =
        new ChassisVelocities(
            input.forward() * drive.getMaxLinearSpeedMetersPerSec(),
            input.left() * drive.getMaxLinearSpeedMetersPerSec(),
            omegaRadPerSec);
    drive.runVelocity(
        fieldSpeeds.toRobotRelative(perspective.headingSeenByDriver(drive.getRotation())));
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
