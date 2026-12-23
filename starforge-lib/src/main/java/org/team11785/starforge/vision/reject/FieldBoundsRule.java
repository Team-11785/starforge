package org.team11785.starforge.vision.reject;

import org.team11785.starforge.vision.PoseObservation;
import org.wpilib.math.geometry.Pose3d;

/**
 * The origin is the field center. The robot center cannot be outside the field walls, give or take
 * a margin.
 */
public class FieldBoundsRule implements RejectionRule {
  private final double halfLengthMeters;
  private final double halfWidthMeters;
  private final double marginMeters;

  /**
   * @param marginMeters how far past a wall still counts as on the field; 0 is the wall itself
   */
  public FieldBoundsRule(double fieldLengthMeters, double fieldWidthMeters, double marginMeters) {
    halfLengthMeters = fieldLengthMeters / 2.0;
    halfWidthMeters = fieldWidthMeters / 2.0;
    this.marginMeters = marginMeters;
  }

  @Override
  public boolean rejects(PoseObservation observation) {
    Pose3d pose = observation.pose();
    return !isWithin(pose.getX(), halfLengthMeters) || !isWithin(pose.getY(), halfWidthMeters);
  }

  private boolean isWithin(double valueMeters, double halfSizeMeters) {
    return Math.abs(valueMeters) <= halfSizeMeters + marginMeters;
  }

  @Override
  public RejectReason reason() {
    return RejectReason.OUT_OF_FIELD;
  }
}
