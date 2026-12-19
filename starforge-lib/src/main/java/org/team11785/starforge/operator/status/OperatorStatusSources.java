package org.team11785.starforge.operator.status;

import org.team11785.starforge.feedback.led.status.AlertCounts;
import org.team11785.starforge.feedback.led.status.MatchState;
import org.team11785.starforge.operator.FilledTargets;
import org.team11785.starforge.operator.OperatorSelection;
import org.team11785.starforge.superstructure.AtGoal;

/**
 * Everything {@link OperatorStatusPublisher} reads. {@code alerts} should be the robot's logged
 * counts ({@code AdvantageKitStatusInputs.alerts}), already updated this loop by the status LEDs.
 */
public record OperatorStatusSources(
    OperatorSelection selection,
    FilledTargets filled,
    HeldPiece heldPiece,
    SuperstructureStatus superstructure,
    AtGoal aligned,
    MatchState match,
    AlertCounts alerts) {}
