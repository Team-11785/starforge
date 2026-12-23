package org.team11785.starforge.swerve.characterization;

import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;
import org.wpilib.command2.Command;
import org.wpilib.command2.SequentialCommandGroup;
import org.wpilib.command2.sysid.SysIdRoutine;
import org.wpilib.math.geometry.Rotation2d;

/** SysId tests for the drive motors. Each test first settles the modules straight for a second. */
public class DriveSysId {
  private static final double SETTLE_SECONDS = 1.0;
  private static final String STATE_LOG_KEY = "Drive/SysIdState";

  private final Drive drive;
  private final SysIdRoutine routine;

  public DriveSysId(Drive drive) {
    this.drive = drive;
    this.routine =
        new SysIdRoutine(
            new SysIdRoutine.Config(null, null, null, new SysIdStateLogger(STATE_LOG_KEY)),
            new SysIdRoutine.Mechanism(new DriveCharacterizationVoltage(drive), null, drive));
  }

  public Command quasistatic(SysIdRoutine.Direction direction) {
    return new SequentialCommandGroup(settleModules(), routine.quasistatic(direction));
  }

  public Command dynamic(SysIdRoutine.Direction direction) {
    return new SequentialCommandGroup(settleModules(), routine.dynamic(direction));
  }

  private Command settleModules() {
    return new PointModules(drive, Rotation2d.ZERO, SETTLE_SECONDS);
  }
}
