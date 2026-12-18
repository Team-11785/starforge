package org.team11785.starforge.vision.reject;

import edu.wpi.first.math.geometry.Pose3d;
import org.team11785.starforge.vision.PoseObservation;

/** The robot center cannot be outside the field walls, give or take a margin. */
public class FieldBoundsRule implements RejectionRule {
  private final double fieldLengthMeters;
  private final double fieldWidthMeters;
  private final double marginMeters;

  /**
   * @param marginMeters how far past a wall still counts as on the field; 0 is the wall itself
   */
  public FieldBoundsRule(double fieldLengthMeters, double fieldWidthMeters, double marginMeters) {
    this.fieldLengthMeters = fieldLengthMeters;
    this.fieldWidthMeters = fieldWidthMeters;
    this.marginMeters = marginMeters;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    Pose3d pose = observation.pose();
    return !isWithin(pose.getX(), fieldLengthMeters) || !isWithin(pose.getY(), fieldWidthMeters);
  }

  private boolean isWithin(double valueMeters, double maxMeters) {
    return valueMeters >= -marginMeters && valueMeters <= maxMeters + marginMeters;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.OUT_OF_FIELD;
  }
}
