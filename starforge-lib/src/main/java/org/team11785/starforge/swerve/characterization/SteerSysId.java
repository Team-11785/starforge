package org.team11785.starforge.swerve.characterization;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.command.PointModules;

/**
 * SysId tests for the steer motors: voltage on every steer motor, drive motors at zero, robot
 * still. Each test first settles the modules straight for a second, so it starts from rest.
 */
public class SteerSysId {
  private static final double SETTLE_SECONDS = 1.0;
  private static final String STATE_LOG_KEY = "Drive/SteerSysIdState";

  private final Drive drive;
  private final SysIdRoutine routine;

  public SteerSysId(Drive drive) {
    this.drive = drive;
    this.routine =
        new SysIdRoutine(
            new SysIdRoutine.Config(null, null, null, new SysIdStateLogger(STATE_LOG_KEY)),
            new SysIdRoutine.Mechanism(
                new SteerCharacterizationVoltage(drive), new SteerSysIdLogger(drive), drive));
  }

  public Command quasistatic(SysIdRoutine.Direction direction) {
    return new SequentialCommandGroup(settleModules(), routine.quasistatic(direction));
  }

  public Command dynamic(SysIdRoutine.Direction direction) {
    return new SequentialCommandGroup(settleModules(), routine.dynamic(direction));
  }

  private Command settleModules() {
    return new PointModules(drive, Rotation2d.kZero, SETTLE_SECONDS);
  }
}
