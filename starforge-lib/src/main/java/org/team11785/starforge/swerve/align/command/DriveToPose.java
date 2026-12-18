package org.team11785.starforge.swerve.align.command;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.align.AlignConstraints;
import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignGoal;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.team11785.starforge.swerve.align.ChassisSpeedsFrames;
import org.team11785.starforge.swerve.align.DriveToPoseController;
import org.team11785.starforge.swerve.align.FixedAlignConstraints;

/**
 * Drives to a field pose with {@link DriveToPoseController}. The goal is chosen once, when the
 * command starts, from the robot's pose then. It either ends at the goal (autos) or holds there
 * until interrupted (a held driver button); {@link #atGoal()} works in both, for rumble or LEDs.
 */
public class DriveToPose extends Command {
  private static final double LOOP_PERIOD_SECONDS = 0.02;

  private final Drive drive;
  private final AlignGoal goalSource;
  private final DriveToPoseController controller;
  private final boolean endAtGoal;
  private final ChassisSpeeds measuredFieldSpeeds = new ChassisSpeeds();
  private final ChassisSpeeds robotSpeeds = new ChassisSpeeds();

  /**
   * @param endAtGoal true to finish once at the goal, false to keep holding the pose
   */
  public DriveToPose(
      Drive drive, AlignGoal goalSource, DriveToPoseController controller, boolean endAtGoal) {
    this.drive = drive;
    this.goalSource = goalSource;
    this.controller = controller;
    this.endAtGoal = endAtGoal;
    addRequirements(drive);
  }

  /** Default gains and tolerance with fixed limits; ends at the goal. */
  public DriveToPose(Drive drive, AlignGoal goalSource, AlignConstraints constraints) {
    this(
        drive,
        goalSource,
        new DriveToPoseController(
            AlignGains.defaults(),
            AlignTolerance.defaults(),
            new FixedAlignConstraints(constraints)),
        true);
  }

  @Override
  public void initialize() {
    Pose2d pose = drive.getPose();
    ChassisSpeedsFrames.toFieldRelative(
        drive.getChassisSpeeds(), pose.getRotation(), measuredFieldSpeeds);
    controller.reset(pose, measuredFieldSpeeds, goalSource.goal(pose));
  }

  @Override
  public void execute() {
    Pose2d pose = drive.getPose();
    ChassisSpeeds fieldSpeeds = controller.calculate(pose, LOOP_PERIOD_SECONDS);
    ChassisSpeedsFrames.toRobotRelative(fieldSpeeds, pose.getRotation(), robotSpeeds);
    drive.runVelocity(robotSpeeds);
    AlignLog.write(controller);
  }

  @Override
  public boolean isFinished() {
    return endAtGoal && controller.atGoal();
  }

  @Override
  public void end(boolean interrupted) {
    drive.stop();
  }

  public boolean atGoal() {
    return controller.atGoal();
  }
}
