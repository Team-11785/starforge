from starforge_tools.analysis.twin.hints.hint_rule import HintRule

ANGLE_HINT = "error depends on arm angle → kG (the cos θ term) or the center of mass is wrong"


class AngleRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "angle"

    def text(self, stat, gravity_name):
        return ANGLE_HINT
