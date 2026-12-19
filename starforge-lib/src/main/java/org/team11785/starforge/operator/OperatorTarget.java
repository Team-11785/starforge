package org.team11785.starforge.operator;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.List;

/**
 * One place the robot can score: its id, where it sits in the operator's grid (column, row, group),
 * which pieces it takes, the robot pose that scores it (blue origin, flipped for red by the robot)
 * and the superstructure state that reaches it, by name.
 *
 * @param row 0 is the bottom row as the operator sees it
 */
public record OperatorTarget(
    String id,
    int column,
    int row,
    String group,
    List<String> allowedPieces,
    Pose2d bluePose,
    String stateName) {
  public OperatorTarget {
    allowedPieces = List.copyOf(allowedPieces);
  }

  public boolean allows(String pieceId) {
    return allowedPieces.contains(pieceId);
  }
}
