package org.team11785.starforge.mechanism.pivot;

import edu.wpi.first.math.geometry.Transform3d;

/**
 * Where a pivot's AdvantageScope component sits: the pivot axis relative to its mount, the axis it
 * turns about, and how the arm angle maps onto the component's angle (CAD often needs it negated or
 * offset).
 *
 * @param axisFromMount the pivot axis relative to the mount pose
 * @param axis what the component turns about: pitch for most arms, roll for a sideways climber
 * @param anglePerRadian +1 or -1: how the arm angle turns the component
 * @param angleOffsetRadians added to the component's angle
 */
public record PivotVisualization(
    Transform3d axisFromMount,
    ComponentAxis axis,
    double anglePerRadian,
    double angleOffsetRadians) {

  /** A component that turns about pitch (y), like most arms and wrists. */
  public PivotVisualization(
      Transform3d axisFromMount, double pitchPerRadian, double pitchOffsetRadians) {
    this(axisFromMount, ComponentAxis.PITCH, pitchPerRadian, pitchOffsetRadians);
  }

  public double componentAngle(double armAngleRadians) {
    return anglePerRadian * armAngleRadians + angleOffsetRadians;
  }
}
