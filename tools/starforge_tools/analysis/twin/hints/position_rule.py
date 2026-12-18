from starforge_tools.analysis.twin.hints.hint_rule import HintRule

HEIGHT_HINT = "error grows with height → kG/stage mass wrong (a stage or spring picking up there?)"
POSITION_HINT = "error depends on position → binding, a cable/spring load, or friction over part of the travel"


class PositionRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "position"

    def text(self, stat, gravity_name):
        return HEIGHT_HINT if gravity_name == "elevator" else POSITION_HINT
