package org.team11785.starforge.feedback.led.status;

/** What the robot-wide LED states read: alerts, battery, match state and the endgame clock. */
public record RobotStatusInputs(
    AlertCounts alerts,
    BatteryMonitor battery,
    MatchState match,
    EndgameCountdown endgame,
    double lowRestingVolts) {}
