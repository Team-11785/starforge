package org.team11785.starforge.swerve.align.command;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.field.AllianceSource;
import org.team11785.starforge.field.DriverPerspective;
import org.team11785.starforge.input.DriveInput;
import org.team11785.starforge.input.ShapedDriveInput;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.align.AlignAssistController;
import org.team11785.starforge.swerve.align.ChassisSpeedsFrames;
import org.wpilib.command2.Command;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.kinematics.ChassisVelocities;

/**
 * The driver translates with the stick (field-relative, like {@code JoystickDrive}) while {@link
 * AlignAssistController} turns the robot and optionally snaps it to a lane. The stick's rotation
 * axis is ignored.
 */
public class AlignAssist extends Command {
  private static final double DEADBAND = 0.1;
  private static final double LOOP_PERIOD_SECONDS = 0.02;
  private static final String HEADING_ERROR_KEY = "Align/Assist/HeadingErrorRadians";

  private final Drive drive;
  private final DriveInput input;
  private final AlignAssistController controller;
  private final DriverPerspective perspective;
  private final ChassisVelocities robotSpeeds = new ChassisVelocities();

  public AlignAssist(
      Drive drive, DriveInput rawInput, AlignAssistController controller, AllianceSource alliance) {
    this.drive = drive;
    input = new ShapedDriveInput(rawInput, DEADBAND);
    this.controller = controller;
    perspective = new DriverPerspective(alliance);
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    controller.reset(drive.getPose(), drive.getChassisSpeeds().omega);
  }

  @Override
  public void execute() {
    Pose2d pose = drive.getPose();
    double speedScale = drive.getMaxLinearSpeedMetersPerSec() * perspective.fieldSign();
    ChassisVelocities fieldSpeeds =
        controller.calculate(
            pose, input.forward() * speedScale, input.left() * speedScale, LOOP_PERIOD_SECONDS);
    ChassisSpeedsFrames.toRobotRelative(fieldSpeeds, pose.getRotation(), robotSpeeds);
    drive.runVelocity(robotSpeeds);
    Logger.recordOutput(HEADING_ERROR_KEY, controller.headingErrorRadians());
  }

  @Override
  public void end(boolean interrupted) {
    drive.stop();
  }
}
