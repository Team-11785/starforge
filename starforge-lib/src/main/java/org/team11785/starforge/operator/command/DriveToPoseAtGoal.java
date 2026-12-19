package org.team11785.starforge.operator.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.superstructure.AtGoal;
import org.team11785.starforge.swerve.align.command.DriveToPose;

/**
 * True while {@code running} is scheduled and its {@link DriveToPose} reached the goal: the app's
 * "aligned" light. {@code running} is the command that is actually scheduled, the group when the
 * {@code DriveToPose} is part of one (a command inside a group never counts as scheduled itself).
 */
public class DriveToPoseAtGoal implements AtGoal {
  private final Command running;
  private final DriveToPose driveToPose;

  public DriveToPoseAtGoal(Command running, DriveToPose driveToPose) {
    this.running = running;
    this.driveToPose = driveToPose;
  }

  /** A {@code DriveToPose} scheduled on its own. */
  public DriveToPoseAtGoal(DriveToPose driveToPose) {
    this(driveToPose, driveToPose);
  }

  @Override
  public boolean atGoal() {
    return running.isScheduled() && driveToPose.atGoal();
  }
}
