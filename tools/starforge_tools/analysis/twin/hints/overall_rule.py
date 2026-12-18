from starforge_tools.analysis.twin.hints.hint_rule import HintRule, runs_fast, runs_slow

OVERALL_BINNING = "overall"
RUNS_FAST = "sim runs fast everywhere → kS too low (same at every speed) or kV too low (grows with speed)"
RUNS_SLOW = "sim runs slow everywhere → kS too high (same at every speed) or kV too high (grows with speed)"
DRIFTS_UP = "sim drifts up everywhere → kG too low"
DRIFTS_DOWN = "sim drifts down everywhere → kG too high"


class OverallRule(HintRule):
    """The mismatch shared by every sample, not localized in any region."""

    def matches(self, stat, gravity_name):
        return stat.binning == OVERALL_BINNING

    def text(self, stat, gravity_name):
        if runs_fast(stat):
            return RUNS_FAST
        if runs_slow(stat):
            return RUNS_SLOW
        return DRIFTS_UP if stat.contrast > 0 else DRIFTS_DOWN
