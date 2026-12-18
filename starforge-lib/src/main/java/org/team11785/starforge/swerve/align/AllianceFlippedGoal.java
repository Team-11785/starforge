package org.team11785.starforge.swerve.align;

import edu.wpi.first.math.geometry.Pose2d;
import org.team11785.starforge.field.AllianceSource;
import org.team11785.starforge.field.FieldSymmetry;

/**
 * Goals written once for the blue alliance and used on both. On red the robot's pose is flipped
 * into the blue half, the blue goal is chosen there (so "nearest" still means nearest), and the
 * answer is flipped back.
 */
public class AllianceFlippedGoal implements AlignGoal {
  private final AlignGoal blueGoal;
  private final FieldSymmetry symmetry;
  private final AllianceSource alliance;

  public AllianceFlippedGoal(AlignGoal blueGoal, FieldSymmetry symmetry, AllianceSource alliance) {
    this.blueGoal = blueGoal;
    this.symmetry = symmetry;
    this.alliance = alliance;
  }

  @Override
  public Pose2d goal(Pose2d robotPose) {
    if (!alliance.isRed()) {
      return blueGoal.goal(robotPose);
    }
    return symmetry.flip(blueGoal.goal(symmetry.flip(robotPose)));
  }
}
