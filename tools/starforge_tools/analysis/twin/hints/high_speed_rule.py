from starforge_tools.analysis.twin.hints.hint_rule import HintRule, runs_fast

TOO_FAST = "sim too fast at high speed → kV too low or friction missing"
TOO_SLOW = "sim too slow at high speed → kV too high, or the robot is current/battery limited and the sim is not"


class HighSpeedRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "speed" and stat.label == "high speed"

    def text(self, stat, gravity_name):
        return TOO_FAST if runs_fast(stat) else TOO_SLOW
