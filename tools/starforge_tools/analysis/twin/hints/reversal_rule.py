from starforge_tools.analysis.twin.hints.hint_rule import HintRule

REVERSING_HINT = "error only when reversing → kS or backlash (slack taken up on each direction change)"


class ReversalRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "reversal" and stat.label == "reversing"

    def text(self, stat, gravity_name):
        return REVERSING_HINT
