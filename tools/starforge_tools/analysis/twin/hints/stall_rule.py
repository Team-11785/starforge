from starforge_tools.analysis.twin.hints.hint_rule import HintRule
from starforge_tools.analysis.twin.regions.stall_detection import LABEL_STALLED

STALL_HINT = ("robot stood still under voltage → hit a wall/hard stop or jammed; the model has no external "
              "load, so leave that stretch out with --window")


class StallRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "stall" and stat.label == LABEL_STALLED

    def text(self, stat, gravity_name):
        return STALL_HINT
