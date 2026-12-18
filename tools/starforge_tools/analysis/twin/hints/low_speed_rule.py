from starforge_tools.analysis.twin.hints.hint_rule import HintRule, runs_fast

TOO_FAST = "sim too fast at low speed → kS too low (more friction on the robot)"
TOO_SLOW = "sim too slow at low speed → kS too high"


class LowSpeedRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "speed" and stat.label == "low speed"

    def text(self, stat, gravity_name):
        return TOO_FAST if runs_fast(stat) else TOO_SLOW
