from starforge_tools.analysis.twin.hints.hint_rule import HintRule, runs_fast
from starforge_tools.analysis.twin.regions.motion_phase import PHASE_CRUISING

TOO_FAST = "sim too fast while holding speed → steady-state gains (kV, kS) too low, not kA"
TOO_SLOW = "sim too slow while holding speed → steady-state gains (kV, kS) too high, not kA"


class CruiseRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "phase" and stat.label == PHASE_CRUISING

    def text(self, stat, gravity_name):
        return TOO_FAST if runs_fast(stat) else TOO_SLOW
