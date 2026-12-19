package org.team11785.starforge.operator;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.field.AllianceSource;
import org.team11785.starforge.field.FieldSymmetry;
import org.team11785.starforge.swerve.align.AlignGoal;

/**
 * The selected target's scoring pose as a {@code DriveToPose} goal, flipped for red with the
 * field's symmetry. With nothing selected the goal is where the robot already is, so the command
 * holds still instead of driving somewhere stale.
 */
public class SelectedTargetGoal implements AlignGoal {
  private final OperatorSelection selection;
  private final FieldSymmetry symmetry;
  private final AllianceSource alliance;

  public SelectedTargetGoal(
      OperatorSelection selection, FieldSymmetry symmetry, AllianceSource alliance) {
    this.selection = selection;
    this.symmetry = symmetry;
    this.alliance = alliance;
  }

  @Override
  public Pose2d goal(Pose2d robotPose) {
    if (!selection.hasTarget()) {
      return robotPose;
    }
    Pose2d bluePose = selection.target().bluePose();
    return alliance.isRed() ? symmetry.flip(bluePose) : bluePose;
  }
}
