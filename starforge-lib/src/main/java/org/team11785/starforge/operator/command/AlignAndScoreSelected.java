package org.team11785.starforge.operator.command;

import org.team11785.starforge.operator.OperatorTargeting;
import org.team11785.starforge.superstructure.AtGoal;
import org.team11785.starforge.superstructure.Superstructure;
import org.team11785.starforge.superstructure.SuperstructureState;
import org.team11785.starforge.superstructure.command.GoToState;
import org.team11785.starforge.swerve.Drive;
import org.team11785.starforge.swerve.align.DriveToPoseController;
import org.team11785.starforge.swerve.align.command.DriveToPose;
import org.wpilib.command2.Command;
import org.wpilib.command2.ParallelCommandGroup;
import org.wpilib.command2.SequentialCommandGroup;

/**
 * The operator's one button: drive to the selected target while the superstructure goes to its
 * state, run the scoring action, mark the target filled, then leave to {@code leaveState}. The
 * target is the one selected when the command starts. The action must not require the drive or the
 * superstructure.
 */
public class AlignAndScoreSelected extends SequentialCommandGroup {
  private final DriveToPose driveToPose;
  private final DriveToPoseAtGoal aligned;

  public AlignAndScoreSelected(
      Drive drive,
      DriveToPoseController controller,
      Superstructure superstructure,
      OperatorTargeting targeting,
      Command scoreAction,
      SuperstructureState leaveState) {
    driveToPose = new DriveToPose(drive, targeting.goal(), controller, true);
    addCommands(
        new ParallelCommandGroup(
            driveToPose, new GoToSelectedState(superstructure, targeting.state())),
        scoreAction,
        new MarkSelectedFilled(targeting.selection(), targeting.filled()),
        new GoToState(superstructure, leaveState));
    aligned = new DriveToPoseAtGoal(this, driveToPose);
  }

  /** True while this runs and the drive has reached the target: for the app and LEDs. */
  public AtGoal aligned() {
    return aligned;
  }
}
