package org.team11785.starforge.mechanism.elevator;

import edu.wpi.first.math.geometry.Translation3d;

/**
 * Where an elevator's AdvantageScope components sit.
 *
 * @param mastOrigin robot-relative origin of the stages
 * @param carriageOffsetMeters how far along the mast the carriage origin sits above the stages'
 * @param stages how the intermediate stages follow the carriage
 */
public record ElevatorVisualization(
    Translation3d mastOrigin, double carriageOffsetMeters, StageKinematics stages) {}
