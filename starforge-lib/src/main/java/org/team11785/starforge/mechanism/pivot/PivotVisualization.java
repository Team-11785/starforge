package org.team11785.starforge.mechanism.pivot;

import edu.wpi.first.math.geometry.Transform3d;

/**
 * Where a pivot's AdvantageScope component sits: the pivot axis relative to its mount, and how the
 * arm angle maps onto the component's pitch (CAD often needs it negated or offset).
 *
 * @param axisFromMount the pivot axis relative to the mount pose
 * @param pitchPerRadian +1 or -1: how the arm angle turns the component
 * @param pitchOffsetRadians added to the component's pitch
 */
public record PivotVisualization(
    Transform3d axisFromMount, double pitchPerRadian, double pitchOffsetRadians) {}
